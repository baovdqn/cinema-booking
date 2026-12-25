package com.billy.cinema_booking;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class MovieApiIT extends IntegrationTest {

    @Test
    void movieLifecycle_create_update_softDelete() throws Exception {
        long id = createdId(post("/movies", """
                {"title": "Dune", "durationMinutes": 155, "releaseDate": "2027-01-01"}"""));
        get("/movies/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMING_SOON"));

        put("/movies/" + id, """
                {"title": "Dune 2", "durationMinutes": 166, "releaseDate": "2027-02-01", "status": "NOW_SHOWING"}""")
                .andExpect(status().isOk());
        get("/movies/" + id)
                .andExpect(jsonPath("$.title").value("Dune 2"))
                .andExpect(jsonPath("$.durationMinutes").value(166));

        delete("/movies/" + id).andExpect(status().isNoContent());
        get("/movies/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ENDED"));
    }

    @Test
    void listMovies_filtersByStatus_sorts_andPaginates() throws Exception {
        for (String movie : new String[] {"B,NOW_SHOWING", "A,NOW_SHOWING", "C,COMING_SOON", "D,ENDED"}) {
            String[] parts = movie.split(",");
            createdId(post("/movies", """
                    {"title": "%s", "durationMinutes": 90, "releaseDate": "2027-01-01", "status": "%s"}"""
                    .formatted(parts[0], parts[1])));
        }

        get("/movies?status=NOW_SHOWING&status=COMING_SOON&sort=title&size=2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title").value(contains("A", "B")))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
        get("/movies").andExpect(jsonPath("$.totalElements").value(4));
    }

    @Test
    void createMovie_titleLongerThanColumn_returns400() throws Exception {
        post("/movies", """
                {"title": "%s", "durationMinutes": 90, "releaseDate": "2027-01-01"}""".formatted("a".repeat(256)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }
}
