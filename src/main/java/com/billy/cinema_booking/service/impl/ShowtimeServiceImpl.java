package com.billy.cinema_booking.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;
import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.entity.SeatType;
import com.billy.cinema_booking.entity.Showtime;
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
    private static final DateTimeFormatter CINEMA_TIME =
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;
    private final SeatRepository seatRepository;

    @Override
    public ShowtimeResponse getShowtimeById(Long id) {
        return ShowtimeResponse.from(findShowtimeOrThrow(id));
    }

    @Override
    @Transactional
    public ShowtimeResponse createShowtime(CreateShowtimeRequest request) {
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
        ensureRoomIsFree(room.getId(), startTime, endTime);

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setStartTime(startTime);
        showtime.setEndTime(endTime);
        showtimeRepository.save(showtime);

        showtimeSeatRepository.insertActiveSeats(showtime.getId(), room.getId(),
                request.prices().get(SeatType.STANDARD),
                request.prices().get(SeatType.VIP),
                request.prices().get(SeatType.COUPLE));
        return ShowtimeResponse.from(showtime);
    }

    @Override
    @Transactional
    public void deleteShowtime(Long id) {
        Showtime showtime = findShowtimeOrThrow(id);
        // showtime_seat không có khóa ngoại nên DB không tự dọn, phải xóa trong cùng transaction.
        showtimeSeatRepository.deleteAllByShowtimeId(id);
        showtimeRepository.delete(showtime);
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

    private void ensureRoomIsFree(Long roomId, Instant startTime, Instant endTime) {
        showtimeRepository
                .findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(roomId, endTime, startTime)
                .ifPresent(existing -> {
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

    private static BusinessException unprocessable(String message) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, message);
    }
}
