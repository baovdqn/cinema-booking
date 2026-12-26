package com.billy.cinema_booking.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.billy.cinema_booking.TestcontainersConfiguration;
import com.billy.cinema_booking.dto.response.ShowtimeListItemResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatStatus;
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
 * Chạy trên Postgres thật, vì exclusion constraint và native query không giả lập được.
 * Mỗi test tự rollback nên không để lại dữ liệu.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ShowtimeRepositoryIT {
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
        room = aRoomInNewCinema("C");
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

    @Test
    void findSchedule_filtersByMovieRangeAndCinema() {
        Showtime first = showtimeRepository.save(aShowtime(SEVEN_PM, NINE_PM));
        showtimeRepository.save(aShowtime(NINE_PM, NINE_PM.plusSeconds(3600)));
        room = aRoomInNewCinema("Other");
        Showtime elsewhere = showtimeRepository.save(aShowtime(SEVEN_PM, NINE_PM));
        PageRequest page = PageRequest.of(0, 20, Sort.by("startTime", "id"));

        // to = NINE_PM không tính vào khoảng, nên suất 21:00 bị loại.
        assertThat(showtimeRepository.findSchedule(movie.getId(), null, SEVEN_PM, NINE_PM, page))
                .extracting(ShowtimeListItemResponse::id).containsExactly(first.getId(), elsewhere.getId());
        assertThat(showtimeRepository.findSchedule(movie.getId(), room.getCinema().getId(), SEVEN_PM, NINE_PM, page))
                .extracting(ShowtimeListItemResponse::cinemaName).containsExactly("Other");
        assertThat(showtimeRepository.findSchedule(-1L, null, SEVEN_PM, NINE_PM, page)).isEmpty();
    }

    /** Chặn N+1 quay lại: số câu SQL không được tăng theo số suất chiếu. */
    @Test
    void findSchedule_usesTwoStatements_regardlessOfRowCount() {
        for (int i = 0; i < 6; i++) {
            room = aRoomInNewCinema("C" + i);
            showtimeRepository.save(aShowtime(SEVEN_PM, NINE_PM));
        }
        em.flush();
        em.clear();
        Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        Page<ShowtimeListItemResponse> result = showtimeRepository.findSchedule(
                movie.getId(), null, SEVEN_PM, NINE_PM, PageRequest.of(0, 5, Sort.by("startTime", "id")));

        assertThat(result.getContent()).hasSize(5).extracting(ShowtimeListItemResponse::cinemaName).doesNotContainNull();
        assertThat(result.getTotalElements()).isEqualTo(6);
        assertThat(statistics.getPrepareStatementCount()).as("1 câu lấy dữ liệu + 1 câu COUNT").isEqualTo(2);
    }

    @Test
    void findSeatMap_returnsPriceAndStatus() {
        aSeat(1, SeatType.STANDARD, true);
        Seat vip = aSeat(2, SeatType.VIP, true);
        Long showtimeId = showtimeRepository.saveAndFlush(aShowtime(SEVEN_PM, NINE_PM)).getId();
        showtimeSeatRepository.insertActiveSeats(showtimeId, room.getId(), 90_000L, 120_000L, null);
        em.createQuery("update ShowtimeSeat s set s.status = 1 where s.showtimeId = :id and s.seatId = :seatId")
                .setParameter("id", showtimeId).setParameter("seatId", vip.getId()).executeUpdate();

        List<ShowtimeSeatResponse> seats = showtimeSeatRepository.findSeatMap(showtimeId);

        assertThat(seats)
                .extracting(ShowtimeSeatResponse::seatNumber, ShowtimeSeatResponse::price, ShowtimeSeatResponse::status)
                .containsExactly(
                        tuple(1, 90_000L, ShowtimeSeatStatus.AVAILABLE),
                        tuple(2, 120_000L, ShowtimeSeatStatus.SOLD));
    }

    private Room aRoomInNewCinema(String cinemaName) {
        Cinema cinema = new Cinema();
        cinema.setName(cinemaName);
        cinema.setAddress("a");
        cinema.setCity("HN");
        em.persist(cinema);
        Room newRoom = new Room();
        newRoom.setName("R");
        newRoom.setCinema(cinema);
        em.persist(newRoom);
        return newRoom;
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
