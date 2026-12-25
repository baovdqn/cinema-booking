package com.billy.cinema_booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

/**
 * Các tình huống nhiều admin thao tác cùng lúc.
 * Bỏ @Lock trong RoomRepository thì test sơ đồ ghế và test tắt phòng sẽ đỏ.
 * Hai test trùng giờ và trùng tên vẫn xanh, vì còn constraint trong DB chặn.
 */
class ConcurrencyIT extends IntegrationTest {
    private static final int REQUESTS = 8;

    private long movie;
    private long cinema;

    @BeforeEach
    void setUp() throws Exception {
        movie = aMovie();
        cinema = aCinema();
    }

    @Test
    void sameSlot_onlyOneShowtimeIsCreated() throws Exception {
        long room = aRoomWithSeats(cinema, "R1");

        List<Integer> statuses = sendTogether(i -> () -> statusOf(createShowtime(movie, room, TOMORROW)));

        assertThat(statuses).containsOnlyOnce(201).filteredOn(s -> s == 409).hasSize(REQUESTS - 1);
        assertThat(count("SELECT count(*) FROM showtime_seat")).isEqualTo(3);
    }

    /** Mỗi request dùng tên hàng khác nhau, nên unique constraint không chặn được. Chỉ có khóa mới chặn. */
    @Test
    void sameRoom_onlyOneSeatLayoutIsCreated() throws Exception {
        long room = aRoom(cinema, "R1");

        List<Integer> statuses = sendTogether(i -> () -> statusOf(post("/rooms/" + room + "/seats", """
                {"rows": [{"row": "%s", "seatCount": 20, "seatType": "STANDARD"}]}""".formatted((char) ('A' + i)))));

        assertThat(statuses).containsOnlyOnce(201).filteredOn(s -> s == 409).hasSize(REQUESTS - 1);
        assertThat(count("SELECT count(*) FROM seat WHERE room_id = ?", room)).isEqualTo(20);
    }

    /** Hai request đều có thể qua bước kiểm tra tên trong service; unique constraint là lớp chặn cuối, và phải ra 409. */
    @Test
    void sameRoomName_isCreatedOnce_andOthersGet409() throws Exception {
        List<Integer> statuses = sendTogether(i -> () -> statusOf(post("/rooms",
                "{\"name\": \"R1\", \"cinemaId\": %d}".formatted(cinema))));

        assertThat(statuses).containsOnlyOnce(201).filteredOn(s -> s == 409).hasSize(REQUESTS - 1);
    }

    @RepeatedTest(10)
    void createShowtime_whileDeactivatingRoomOrCinema_neverLeavesShowtimeInInactiveRoom() throws Exception {
        long room = aRoomWithSeats(cinema, "R1");
        long otherCinema = aCinema();
        long otherRoom = aRoomWithSeats(otherCinema, "R1");

        runTogether(
                () -> statusOf(createShowtime(movie, room, TOMORROW)),
                () -> statusOf(delete("/rooms/" + room)),
                () -> statusOf(createShowtime(movie, otherRoom, TOMORROW)),
                () -> statusOf(delete("/cinemas/" + otherCinema)));

        assertThat(count("""
                SELECT count(*) FROM showtime s JOIN room r ON r.id = s.room_id JOIN cinema c ON c.id = r.cinema_id
                WHERE NOT r.is_active OR NOT c.is_active""")).isZero();
    }

    private interface RequestFactory {
        Callable<Integer> create(int index);
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> sendTogether(RequestFactory factory) throws Exception {
        List<Integer> statuses = runTogether(
                IntStream.range(0, REQUESTS).mapToObj(factory::create).toArray(Callable[]::new));
        Collections.sort(statuses);
        return statuses;
    }
}
