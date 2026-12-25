package com.billy.cinema_booking.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.entity.Seat;
import com.billy.cinema_booking.entity.SeatType;
import com.billy.cinema_booking.entity.Showtime;
import com.billy.cinema_booking.entity.ShowtimeSeat;
import com.billy.cinema_booking.exception.GlobalExceptionHandler;

import jakarta.persistence.EntityManager;

/**
 * Chạy trên Postgres thật (cần docker compose up), vì exclusion constraint và native query không giả lập được.
 * Mỗi test tự rollback nên không để lại dữ liệu.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ShowtimeRepositoryTest {
    private static final Instant SEVEN_PM = Instant.parse("2030-01-30T12:00:00Z");
    private static final Instant NINE_PM = Instant.parse("2030-01-30T14:00:00Z");

    @Autowired
    private EntityManager em;
    @Autowired
    private ShowtimeRepository showtimeRepository;
    @Autowired
    private ShowtimeSeatRepository showtimeSeatRepository;

    private Movie movie;
    private Room room;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setTitle("Dune");
        movie.setDurationMinutes(120);
        movie.setReleaseDate(LocalDate.of(2030, 1, 1));
        movie.setCreatedAt(Instant.now());
        movie.setUpdatedAt(Instant.now());
        em.persist(movie);
        Cinema cinema = new Cinema();
        cinema.setName("C");
        cinema.setAddress("a");
        cinema.setCity("HN");
        em.persist(cinema);
        room = new Room();
        room.setName("R");
        room.setCinema(cinema);
        em.persist(room);
    }

    @Test
    void insertActiveSeats_copiesPriceByType_andSkipsInactiveSeats() {
        Seat standard = aSeat(1, SeatType.STANDARD, true);
        Seat vip = aSeat(2, SeatType.VIP, true);
        aSeat(3, SeatType.VIP, false);
        Long showtimeId = showtimeRepository.saveAndFlush(aShowtime(SEVEN_PM, NINE_PM)).getId();

        int inserted = showtimeSeatRepository.insertActiveSeats(showtimeId, room.getId(), 90_000L, 120_000L, null);

        assertThat(inserted).isEqualTo(2);
        assertThat(em.createQuery("from ShowtimeSeat s where s.showtimeId = :id order by s.seatId", ShowtimeSeat.class)
                .setParameter("id", showtimeId).getResultList())
                .extracting(ShowtimeSeat::getSeatId, ShowtimeSeat::getPrice, ShowtimeSeat::getStatus)
                .containsExactly(
                        tuple(standard.getId(), 90_000L, ShowtimeSeat.STATUS_AVAILABLE),
                        tuple(vip.getId(), 120_000L, ShowtimeSeat.STATUS_AVAILABLE));
        assertThat(showtimeSeatRepository.deleteAllByShowtimeId(showtimeId)).isEqualTo(2);
    }

    @Test
    void overlappingShowtime_isFoundByQuery_andRejectedByDatabase() {
        showtimeRepository.saveAndFlush(aShowtime(SEVEN_PM, NINE_PM));
        Instant start = NINE_PM.minusSeconds(1);
        Instant end = NINE_PM.plusSeconds(3600);

        assertThat(showtimeRepository.findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
                room.getId(), end, start)).isPresent();
        // Dùng exception thật từ Postgres để chắc chắn handler nhận ra và trả 409, không phải 500.
        assertThatThrownBy(() -> showtimeRepository.saveAndFlush(aShowtime(start, end)))
                .isInstanceOfSatisfying(DataIntegrityViolationException.class,
                        ex -> assertThat(new GlobalExceptionHandler().handleDataIntegrityViolation(ex).getStatusCode())
                                .isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void backToBackShowtimes_areAllowed() {
        showtimeRepository.saveAndFlush(aShowtime(SEVEN_PM, NINE_PM));
        Instant end = NINE_PM.plusSeconds(3600);

        assertThat(showtimeRepository.findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
                room.getId(), end, NINE_PM)).isEmpty();
        assertThat(showtimeRepository.saveAndFlush(aShowtime(NINE_PM, end)).getId()).isNotNull();
    }

    private Showtime aShowtime(Instant start, Instant end) {
        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setStartTime(start);
        showtime.setEndTime(end);
        return showtime;
    }

    private Seat aSeat(int number, SeatType type, boolean active) {
        Seat seat = new Seat();
        seat.setRoom(room);
        seat.setSeatRow("A");
        seat.setSeatNumber(number);
        seat.setSeatType(type);
        seat.setIsActive(active);
        em.persist(seat);
        return seat;
    }
}
