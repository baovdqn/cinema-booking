package com.billy.cinema_booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

/**
 * Lớp cha của các test gọi API qua đủ các tầng: controller, service, repository, Postgres.
 * Không dùng @Transactional ở đây: dữ liệu phải commit thật thì mới thấy lỗi của khóa và constraint.
 * Vì vậy mỗi test bắt đầu bằng việc xóa sạch các bảng.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class IntegrationTest {
    protected static final Instant TOMORROW = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("TRUNCATE showtime_seat, showtime, seat, room, cinema, movie RESTART IDENTITY CASCADE");
    }

    protected ResultActions get(String url) throws Exception {
        return mockMvc.perform(request(HttpMethod.GET, url));
    }

    protected ResultActions delete(String url) throws Exception {
        return mockMvc.perform(request(HttpMethod.DELETE, url));
    }

    protected ResultActions send(HttpMethod method, String url, String body) throws Exception {
        return mockMvc.perform(request(method, url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected ResultActions post(String url, String body) throws Exception {
        return send(HttpMethod.POST, url, body);
    }

    protected ResultActions put(String url, String body) throws Exception {
        return send(HttpMethod.PUT, url, body);
    }

    protected static int statusOf(ResultActions result) {
        return result.andReturn().getResponse().getStatus();
    }

    protected long aMovie() throws Exception {
        return createdId(post("/movies", """
                {"title": "Dune", "durationMinutes": 120, "releaseDate": "2027-01-01", "status": "NOW_SHOWING"}"""));
    }

    protected long aCinema() throws Exception {
        return createdId(post("/cinemas", """
                {"name": "Billy Hà Nội", "address": "1 Bà Triệu", "city": "Hà Nội"}"""));
    }

    protected long aRoom(long cinemaId, String name) throws Exception {
        return createdId(post("/rooms", """
                {"name": "%s", "cinemaId": %d}""".formatted(name, cinemaId)));
    }

    /** Phòng có 2 ghế thường (hàng A) và 1 ghế VIP (hàng B). */
    protected long aRoomWithSeats(long cinemaId, String name) throws Exception {
        long roomId = aRoom(cinemaId, name);
        assertThat(statusOf(post("/rooms/" + roomId + "/seats", """
                {"rows": [{"row": "A", "seatCount": 2, "seatType": "STANDARD"},
                          {"row": "B", "seatCount": 1, "seatType": "VIP"}]}"""))).isEqualTo(201);
        return roomId;
    }

    protected ResultActions createShowtime(long movieId, long roomId, Instant startTime) throws Exception {
        return post("/showtimes", """
                {"movieId": %d, "roomId": %d, "startTime": "%s", "prices": {"STANDARD": 90000, "VIP": 120000}}"""
                .formatted(movieId, roomId, startTime));
    }

    protected static long createdId(ResultActions result) throws Exception {
        assertThat(statusOf(result)).isEqualTo(201);
        Number id = JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    protected long count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    /** Chạy các việc cùng một lúc, mỗi việc một thread, và trả kết quả theo đúng thứ tự truyền vào. */
    @SafeVarargs
    protected static <T> List<T> runTogether(Callable<T>... tasks) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(tasks.length)) {
            List<Future<T>> futures = Stream.of(tasks).map(task -> executor.submit(() -> {
                start.await();
                return task.call();
            })).toList();
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return results;
        }
    }
}
