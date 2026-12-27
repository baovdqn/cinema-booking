package com.billy.cinema_booking.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.ShowtimeListItemResponse;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatMapResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatResponse;
import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.entity.SeatType;
import com.billy.cinema_booking.entity.Showtime;
import com.billy.cinema_booking.entity.ShowtimeSeat;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.MovieRepository;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.SeatRepository;
import com.billy.cinema_booking.repository.ShowtimeRepository;
import com.billy.cinema_booking.repository.ShowtimeSeatRepository;
import com.billy.cinema_booking.service.ShowtimeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowtimeServiceImpl implements ShowtimeService {
    /** Lưu UTC, chỉ đổi sang giờ rạp khi hiển thị cho người đọc. */
    private static final ZoneId CINEMA_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter CINEMA_TIME =
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").withZone(CINEMA_ZONE);
    /** Đóng bán vé trước giờ chiếu 15 phút (01-requirements.md, mục 4). */
    private static final Duration SALES_CLOSE_BEFORE_START = Duration.ofMinutes(15);

    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;
    private final SeatRepository seatRepository;
    private final Clock clock;

    @Override
    public PageResponse<ShowtimeListItemResponse> getSchedule(
            Long movieId, Long cinemaId, LocalDate date, Pageable pageable) {
        LocalDate day = date != null ? date : LocalDate.now(clock.withZone(CINEMA_ZONE));
        Instant dayStart = day.atStartOfDay(CINEMA_ZONE).toInstant();
        Instant dayEnd = day.plusDays(1).atStartOfDay(CINEMA_ZONE).toInstant();
        // Ẩn các suất đã đóng bán, khách không mua được nữa.
        Instant firstOnSale = clock.instant().plus(SALES_CLOSE_BEFORE_START);
        Instant from = firstOnSale.isAfter(dayStart) ? firstOnSale : dayStart;

        // Nhiều rạp chiếu cùng giờ, nên thêm id để thứ tự giữa các trang luôn cố định.
        Pageable stablePageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id")));
        return PageResponse.from(showtimeRepository.findSchedule(movieId, cinemaId, from, dayEnd, stablePageable));
    }

    @Override
    public ShowtimeSeatMapResponse getSeatMap(Long showtimeId) {
        List<ShowtimeSeatResponse> seats = showtimeSeatRepository.findSeatMap(showtimeId);
        // Suất nào cũng có ghế, nên chỉ cần kiểm tra suất tồn tại khi không thấy ghế nào.
        if (seats.isEmpty()) {
            findShowtimeOrThrow(showtimeId);
        }
        return ShowtimeSeatMapResponse.from(showtimeId, seats);
    }

    @Override
    public ShowtimeResponse getShowtimeById(Long id) {
        return ShowtimeResponse.from(findShowtimeOrThrow(id));
    }

    @Override
    @Transactional
    public ShowtimeResponse createShowtime(CreateShowtimeRequest request) {
        return saveWithSeats(new Showtime(), request);
    }

    @Override
    @Transactional
    public ShowtimeResponse updateShowtime(Long id, CreateShowtimeRequest request) {
        Showtime showtime = findShowtimeForUpdateOrThrow(id);
        ensureStillEditable(showtime);
        return saveWithSeats(showtime, request);
    }

    /** Dùng chung cho tạo và sửa. Suất mới thì chưa có id. */
    private ShowtimeResponse saveWithSeats(Showtime showtime, CreateShowtimeRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .filter(m -> m.getStatus() != MovieStatus.ENDED)
                .orElseThrow(() -> unprocessable(
                        "Phim với id " + request.movieId() + " không tồn tại hoặc đã ngừng chiếu"));
        // Khóa phòng: tạo suất, tắt phòng và tắt rạp phải chờ nhau (xem RoomServiceImpl, CinemaServiceImpl).
        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .filter(r -> r.getIsActive() && r.getCinema().getIsActive())
                .orElseThrow(() -> unprocessable(
                        "Phòng với id " + request.roomId() + " không tồn tại hoặc đã ngừng hoạt động"));
        ensurePricesCoverRoom(room.getId(), request.prices());

        Instant startTime = request.startTime();
        Instant endTime = startTime.plus(Duration.ofMinutes(movie.getDurationMinutes()));
        ensureRoomIsFree(room.getId(), startTime, endTime, showtime.getId());

        boolean isNew = showtime.getId() == null;
        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setStartTime(startTime);
        showtime.setEndTime(endTime);
        // Flush ngay để updatedAt trong response là giá trị mới và lỗi trùng giờ từ DB văng ra sớm.
        showtimeRepository.saveAndFlush(showtime);

        if (!isNew) {
            showtimeSeatRepository.deleteAllByShowtimeId(showtime.getId());
        }
        showtimeSeatRepository.insertActiveSeats(showtime.getId(), room.getId(),
                request.prices().get(SeatType.STANDARD),
                request.prices().get(SeatType.VIP),
                request.prices().get(SeatType.COUPLE));
        return ShowtimeResponse.from(showtime);
    }

    @Override
    @Transactional
    public void deleteShowtime(Long id) {
        Showtime showtime = findShowtimeForUpdateOrThrow(id);
        // showtime_seat không có khóa ngoại nên DB không tự dọn, phải xóa trong cùng transaction.
        showtimeSeatRepository.deleteAllByShowtimeId(id);
        showtimeRepository.delete(showtime);
    }

    private void ensureStillEditable(Showtime showtime) {
        if (!showtime.getStartTime().isAfter(clock.instant().plus(SALES_CLOSE_BEFORE_START))) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Suất " + showtime.getId() + " đã đóng bán, không thể sửa");
        }
        if (showtimeSeatRepository.existsByShowtimeIdAndStatus(showtime.getId(), ShowtimeSeat.STATUS_SOLD)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Suất " + showtime.getId() + " đã bán vé, không thể sửa");
        }
    }

    private void ensurePricesCoverRoom(Long roomId, Map<SeatType, Long> prices) {
        List<SeatType> seatTypes = seatRepository.findActiveSeatTypes(roomId);
        if (seatTypes.isEmpty()) {
            throw unprocessable("Phòng " + roomId + " chưa có ghế nào đang hoạt động");
        }
        List<SeatType> missing = seatTypes.stream().filter(type -> !prices.containsKey(type)).sorted().toList();
        if (!missing.isEmpty()) {
            throw unprocessable("Thiếu giá cho loại ghế: " + missing);
        }
    }

    /** @param showtimeId suất đang sửa, để không tự coi là trùng với chính nó; null khi tạo mới. */
    private void ensureRoomIsFree(Long roomId, Instant startTime, Instant endTime, Long showtimeId) {
        Optional<Showtime> overlapping = showtimeId == null
                ? showtimeRepository.findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
                        roomId, endTime, startTime)
                : showtimeRepository.findFirstByRoomIdAndIdNotAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
                        roomId, showtimeId, endTime, startTime);
        overlapping.ifPresent(existing -> {
                    throw new BusinessException(HttpStatus.CONFLICT, String.format(
                            "Phòng %d đã có suất chiếu từ %s đến %s", roomId,
                            CINEMA_TIME.format(existing.getStartTime()),
                            CINEMA_TIME.format(existing.getEndTime())));
                });
    }

    private Showtime findShowtimeOrThrow(Long id) {
        return showtimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + id));
    }

    private Showtime findShowtimeForUpdateOrThrow(Long id) {
        return showtimeRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + id));
    }

    private static BusinessException unprocessable(String message) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, message);
    }
}
