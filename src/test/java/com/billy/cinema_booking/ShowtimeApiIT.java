package com.billy.cinema_booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

class ShowtimeApiIT extends IntegrationTest {
    private static final Duration MOVIE_LENGTH = Duration.ofMinutes(120);

    private long movie;
    private long cinema;
    private long room;

    @BeforeEach
    void setUp() throws Exception {
        movie = aMovie();
        cinema = aCinema();
        room = aRoomWithSeats(cinema, "R1");
    }

    @Test
    void showtimeLifecycle_generatesSeats_andDeletesThemToo() throws Exception {
        long brokenSeat = count("SELECT min(id) FROM seat WHERE room_id = ?", room);
        send(HttpMethod.PATCH, "/seats/" + brokenSeat, "{\"isActive\": false}").andExpect(status().isOk());

        long id = createdId(createShowtime(movie, room, TOMORROW));

        get("/showtimes/" + id).andExpect(jsonPath("$.endTime").value(TOMORROW.plus(MOVIE_LENGTH).toString()));
        get("/showtimes/" + id + "/seats")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[*].row").value(contains("A", "B")))
                .andExpect(jsonPath("$.rows[*].seats[*].price").value(contains(90000, 120000)))
                .andExpect(jsonPath("$.rows[0].seats[0].seatNumber").value(2))
                .andExpect(jsonPath("$.rows[0].seats[0].status").value("AVAILABLE"));

        delete("/showtimes/" + id).andExpect(status().isNoContent());
        get("/showtimes/" + id).andExpect(status().isNotFound());
        get("/showtimes/" + id + "/seats").andExpect(status().isNotFound());
        assertThat(count("SELECT count(*) FROM showtime_seat")).isZero();
    }

    @Test
    void overlappingShowtime_isRejected_butBackToBackAndOtherRoomsAreFine() throws Exception {
        createdId(createShowtime(movie, room, TOMORROW));

        createShowtime(movie, room, TOMORROW.plusSeconds(60)).andExpect(status().isConflict());
        createShowtime(movie, room, TOMORROW.plus(MOVIE_LENGTH)).andExpect(status().isCreated());
        createShowtime(movie, aRoomWithSeats(cinema, "R2"), TOMORROW).andExpect(status().isCreated());
    }

    @Test
    void updateShowtime_movesToAnotherRoom_andRegeneratesSeats() throws Exception {
        long id = createdId(createShowtime(movie, room, TOMORROW));
        long otherRoom = aRoomWithSeats(cinema, "R2");

        // Dời 30 phút, chồng lên chính giờ cũ: không được tự coi là trùng lịch.
        updateShowtime(id, room, TOMORROW.plusSeconds(1800)).andExpect(status().isOk());
        updateShowtime(id, otherRoom, TOMORROW).andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value((int) otherRoom));

        assertThat(count("SELECT count(*) FROM showtime_seat ss JOIN seat s ON s.id = ss.seat_id "
                + "WHERE ss.showtime_id = ? AND s.room_id <> ?", id, otherRoom)).isZero();
        get("/showtimes/" + id + "/seats").andExpect(jsonPath("$.rows[*].seats[*].price").value(hasItem(70000)));
    }

    /** Lỗi giữa chừng hay bị từ chối đều phải giữ nguyên suất và ghế cũ. */
    @Test
    void rejectedUpdate_keepsShowtimeAndSeats() throws Exception {
        long id = createdId(createShowtime(movie, room, TOMORROW));
        long otherRoom = aRoomWithSeats(cinema, "R2");
        createdId(createShowtime(movie, otherRoom, TOMORROW));
        long seats = count("SELECT count(*) FROM showtime_seat WHERE showtime_id = ?", id);

        updateShowtime(id, otherRoom, TOMORROW).andExpect(status().isConflict());
        jdbc.update("UPDATE showtime_seat SET status = 1 WHERE showtime_id = ?", id);
        updateShowtime(id, room, TOMORROW.plusSeconds(1800)).andExpect(status().isConflict());

        get("/showtimes/" + id).andExpect(jsonPath("$.startTime").value(TOMORROW.toString()))
                .andExpect(jsonPath("$.roomId").value((int) room));
        assertThat(count("SELECT count(*) FROM showtime_seat WHERE showtime_id = ? AND status = 1", id)).isEqualTo(seats);
    }

    private ResultActions updateShowtime(long id, long roomId, Instant start) throws Exception {
        return send(HttpMethod.PUT, "/showtimes/" + id, """
                {"movieId": %d, "roomId": %d, "startTime": "%s", "prices": {"STANDARD": 70000, "VIP": 80000, "COUPLE": 90000}}"""
                .formatted(movie, roomId, start));
    }

    /** Transaction phải rollback cả showtime, không để lại suất chiếu không có ghế. */
    @Test
    void rejectedShowtime_leavesNothingBehind() throws Exception {
        createShowtime(movie, aRoom(cinema, "Empty"), TOMORROW).andExpect(status().isUnprocessableContent());
        delete("/movies/" + movie).andExpect(status().isNoContent());
        createShowtime(movie, room, TOMORROW).andExpect(status().isUnprocessableContent());

        assertThat(count("SELECT count(*) FROM showtime")).isZero();
    }

    @Test
    void schedule_filtersByMovieDayAndCinema() throws Exception {
        long otherCinema = aCinema();
        createdId(createShowtime(movie, room, TOMORROW));
        createdId(createShowtime(movie, aRoomWithSeats(otherCinema, "R9"), TOMORROW));
        createdId(createShowtime(movie, room, TOMORROW.plus(Duration.ofDays(1))));
        LocalDate day = LocalDate.ofInstant(TOMORROW, ZoneId.of("Asia/Ho_Chi_Minh"));
        String url = "/showtimes?movieId=" + movie + "&date=" + day;

        get(url).andExpect(status().isOk()).andExpect(jsonPath("$.data[*].roomName").value(contains("R1", "R9")));
        get(url + "&cinemaId=" + otherCinema).andExpect(jsonPath("$.data[*].cinemaId").value(contains((int) otherCinema)));
        get("/showtimes?movieId=999&date=" + day).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void roomAndCinema_canOnlyBeDeactivated_afterShowtimesFinish() throws Exception {
        long id = createdId(createShowtime(movie, room, TOMORROW));
        delete("/rooms/" + room).andExpect(status().isConflict());
        delete("/cinemas/" + cinema).andExpect(status().isConflict());

        Instant yesterday = TOMORROW.minus(Duration.ofDays(2));
        jdbc.update("UPDATE showtime SET start_time = CAST(? AS timestamptz), end_time = CAST(? AS timestamptz) WHERE id = ?",
                yesterday.toString(), yesterday.plus(MOVIE_LENGTH).toString(), id);

        delete("/rooms/" + room).andExpect(status().isNoContent());
        delete("/cinemas/" + cinema).andExpect(status().isNoContent());
    }
}
