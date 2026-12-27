package com.billy.cinema_booking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatMapResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatStatus;
import com.billy.cinema_booking.entity.Cinema;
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

@ExtendWith(MockitoExtension.class)
class ShowtimeServiceImplTest {
    private static final Instant START = Instant.parse("2030-01-30T12:00:00Z");

    @Mock
    private ShowtimeRepository showtimeRepository;
    @Mock
    private ShowtimeSeatRepository showtimeSeatRepository;
    @Mock
    private MovieRepository movieRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private SeatRepository seatRepository;
    /** 20:00 ngày 30/01 giờ UTC, tức đã sang 03:00 ngày 31/01 ở Việt Nam. */
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2030-01-30T20:00:00Z"), ZoneOffset.UTC);

    @InjectMocks
    private ShowtimeServiceImpl showtimeService;

    private Movie movie;
    private Room room;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setId(1L);
        movie.setDurationMinutes(120);
        movie.setStatus(MovieStatus.NOW_SHOWING);
        room = new Room();
        room.setId(2L);
        room.setCinema(new Cinema());
        lenient().when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        lenient().when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(room));
        lenient().when(seatRepository.findActiveSeatTypes(2L)).thenReturn(List.of(SeatType.STANDARD, SeatType.VIP));
    }

    @Test
    void createShowtime_computesEndTime_andGeneratesSeats() {
        when(showtimeRepository.saveAndFlush(any())).thenAnswer(inv -> {
            Showtime saved = inv.getArgument(0);
            saved.setId(9L);
            return saved;
        });

        ShowtimeResponse result = showtimeService.createShowtime(
                request(Map.of(SeatType.STANDARD, 90_000L, SeatType.VIP, 120_000L)));

        assertThat(result.endTime()).isEqualTo(Instant.parse("2030-01-30T14:00:00Z"));
        verify(showtimeSeatRepository).insertActiveSeats(9L, 2L, 90_000L, 120_000L, null);
    }

    @Test
    void createShowtime_endedMovie_isUnprocessable() {
        movie.setStatus(MovieStatus.ENDED);
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT, "Phim", () -> showtimeService.createShowtime(validRequest()));
    }

    @Test
    void createShowtime_unknownMovieOrRoom_isUnprocessable() {
        Map<SeatType, Long> prices = Map.of(SeatType.STANDARD, 1L);
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT, "Phim",
                () -> showtimeService.createShowtime(new CreateShowtimeRequest(99L, 2L, START, prices)));
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT, "Phòng",
                () -> showtimeService.createShowtime(new CreateShowtimeRequest(1L, 99L, START, prices)));
    }

    @Test
    void createShowtime_inactiveCinema_isUnprocessable() {
        room.getCinema().setIsActive(false);
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT, "Phòng", () -> showtimeService.createShowtime(validRequest()));
    }

    @Test
    void createShowtime_roomWithoutActiveSeats_isUnprocessable() {
        when(seatRepository.findActiveSeatTypes(2L)).thenReturn(List.of());
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT, "chưa có ghế",
                () -> showtimeService.createShowtime(validRequest()));
    }

    @Test
    void createShowtime_missingPriceForExistingSeatType_isUnprocessable() {
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT, "VIP",
                () -> showtimeService.createShowtime(request(Map.of(SeatType.STANDARD, 90_000L))));
    }

    @Test
    void createShowtime_overlap_isConflict_andMessageUsesCinemaTimeZone() {
        Showtime existing = new Showtime();
        existing.setStartTime(START);
        existing.setEndTime(START.plusSeconds(3600));
        when(showtimeRepository.findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
                2L, START.plusSeconds(7200), START)).thenReturn(Optional.of(existing));

        assertRejected(HttpStatus.CONFLICT, "19:00 30/01/2030", () -> showtimeService.createShowtime(validRequest()));
    }

    @Test
    void getSchedule_futureDate_coversWholeDayInCinemaTimeZone() {
        assertScheduleRange(LocalDate.of(2030, 2, 5), "2030-02-04T17:00:00Z", "2030-02-05T17:00:00Z");
    }

    @Test
    void getSchedule_withoutDate_usesTodayInVietnam_andHidesShowtimesClosedForSale() {
        assertScheduleRange(null, "2030-01-30T20:15:00Z", "2030-01-31T17:00:00Z");
    }

    private void assertScheduleRange(LocalDate date, String from, String to) {
        PageRequest expectedPage = PageRequest.of(1, 5, Sort.by("startTime", "id"));
        when(showtimeRepository.findSchedule(1L, 3L, Instant.parse(from), Instant.parse(to), expectedPage))
                .thenReturn(Page.empty());

        showtimeService.getSchedule(1L, 3L, date, PageRequest.of(1, 5, Sort.by("startTime")));

        verify(showtimeRepository).findSchedule(1L, 3L, Instant.parse(from), Instant.parse(to), expectedPage);
    }

    @Test
    void getSeatMap_groupsByRow_andTranslatesStatus() {
        when(showtimeSeatRepository.findSeatMap(9L)).thenReturn(List.of(
                aSeat("B", 1, ShowtimeSeat.STATUS_SOLD),
                aSeat("B", 2, ShowtimeSeat.STATUS_AVAILABLE),
                aSeat("A", 1, ShowtimeSeat.STATUS_AVAILABLE)));

        ShowtimeSeatMapResponse result = showtimeService.getSeatMap(9L);

        assertThat(result.rows()).extracting(ShowtimeSeatMapResponse.Row::row).containsExactly("B", "A");
        assertThat(result.rows().get(0).seats()).extracting(ShowtimeSeatResponse::status)
                .containsExactly(ShowtimeSeatStatus.SOLD, ShowtimeSeatStatus.AVAILABLE);
        verifyNoInteractions(showtimeRepository);
    }

    private static ShowtimeSeatResponse aSeat(String row, int number, short status) {
        return new ShowtimeSeatResponse(number, row, number, SeatType.STANDARD, 90_000L, status);
    }

    @Test
    void getSeatMap_unknownShowtime_throwsNotFound() {
        assertThatThrownBy(() -> showtimeService.getSeatMap(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateShowtime_recomputesEndTime_andRegeneratesSeats() {
        Showtime showtime = anExistingShowtime(Instant.parse("2030-02-01T12:00:00Z"));

        ShowtimeResponse result = showtimeService.updateShowtime(9L, validRequest());

        assertThat(result.endTime()).isEqualTo(Instant.parse("2030-01-30T14:00:00Z"));
        assertThat(showtime.getRoom()).isSameAs(room);
        assertThat(showtime.getMovie()).isSameAs(movie);
        InOrder order = inOrder(showtimeSeatRepository);
        order.verify(showtimeSeatRepository).deleteAllByShowtimeId(9L);
        order.verify(showtimeSeatRepository).insertActiveSeats(9L, 2L, 90_000L, 120_000L, null);
    }

    @Test
    void updateShowtime_unknownId_throwsNotFound() {
        assertThatThrownBy(() -> showtimeService.updateShowtime(9L, validRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(showtimeSeatRepository);
    }

    /** Clock đang là 20:00Z, nên suất chiếu lúc 20:15Z trở về trước đã đóng bán. */
    @Test
    void updateShowtime_salesClosed_isConflict() {
        anExistingShowtime(Instant.parse("2030-01-30T20:15:00Z"));

        assertUpdateRejected(HttpStatus.CONFLICT, "đóng bán");
        verifyNoInteractions(showtimeSeatRepository);
    }

    @Test
    void updateShowtime_withSoldSeat_isConflict() {
        anExistingShowtime(Instant.parse("2030-02-01T12:00:00Z"));
        when(showtimeSeatRepository.existsByShowtimeIdAndStatus(9L, ShowtimeSeat.STATUS_SOLD)).thenReturn(true);

        assertUpdateRejected(HttpStatus.CONFLICT, "đã bán");
    }

    @Test
    void updateShowtime_overlapWithAnotherShowtime_isConflict() {
        anExistingShowtime(Instant.parse("2030-02-01T12:00:00Z"));
        Showtime other = new Showtime();
        other.setStartTime(START);
        other.setEndTime(START.plusSeconds(3600));
        when(showtimeRepository.findFirstByRoomIdAndIdNotAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
                2L, 9L, START.plusSeconds(7200), START)).thenReturn(Optional.of(other));

        assertUpdateRejected(HttpStatus.CONFLICT, "đã có suất chiếu");
    }

    private Showtime anExistingShowtime(Instant startTime) {
        Showtime showtime = new Showtime();
        showtime.setId(9L);
        showtime.setStartTime(startTime);
        when(showtimeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(showtime));
        return showtime;
    }

    private void assertUpdateRejected(HttpStatus status, String messagePart) {
        assertThatThrownBy(() -> showtimeService.updateShowtime(9L, validRequest()))
                .isInstanceOfSatisfying(BusinessException.class, ex -> {
                    assertThat(ex.getStatus()).isEqualTo(status);
                    assertThat(ex.getMessage()).contains(messagePart);
                });
        verify(showtimeSeatRepository, never()).deleteAllByShowtimeId(any());
    }

    @Test
    void deleteShowtime_removesSeatsBeforeShowtime() {
        Showtime showtime = new Showtime();
        when(showtimeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(showtime));

        showtimeService.deleteShowtime(9L);

        InOrder order = inOrder(showtimeSeatRepository, showtimeRepository);
        order.verify(showtimeSeatRepository).deleteAllByShowtimeId(9L);
        order.verify(showtimeRepository).delete(showtime);
    }

    @Test
    void deleteShowtime_unknownId_throwsNotFound() {
        assertThatThrownBy(() -> showtimeService.deleteShowtime(9L)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(showtimeSeatRepository);
    }

    private void assertRejected(HttpStatus status, String messagePart, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BusinessException.class, ex -> {
            assertThat(ex.getStatus()).isEqualTo(status);
            assertThat(ex.getMessage()).contains(messagePart);
        });
        verify(showtimeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(showtimeSeatRepository);
    }

    private static CreateShowtimeRequest validRequest() {
        return request(Map.of(SeatType.STANDARD, 90_000L, SeatType.VIP, 120_000L));
    }

    private static CreateShowtimeRequest request(Map<SeatType, Long> prices) {
        return new CreateShowtimeRequest(1L, 2L, START, prices);
    }
}
