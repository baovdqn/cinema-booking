package com.billy.cinema_booking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.billy.cinema_booking.dto.response.MovieResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.entity.MovieStatus;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.service.MovieService;

@WebMvcTest(MovieController.class)
class MovieControllerTest {
    private static final MovieResponse MOVIE = new MovieResponse(1L, "Dune", 155, LocalDate.of(2027, 1, 1), null,
            MovieStatus.NOW_SHOWING, Instant.EPOCH, Instant.EPOCH);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    @Test
    void getAllMovies_bindsStatusesAndPaging() throws Exception {
        when(movieService.getAllMovies(List.of(MovieStatus.NOW_SHOWING, MovieStatus.ENDED),
                PageRequest.of(1, 5, Sort.by("title").descending())))
                .thenReturn(new PageResponse<>(List.of(MOVIE), 1, 5, 6, 2));

        mockMvc.perform(get("/movies?status=NOW_SHOWING,ENDED&page=1&size=5&sort=title,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("Dune"))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void getAllMovies_unknownStatusOrSortField_returns400() throws Exception {
        mockMvc.perform(get("/movies?status=OLD")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
        mockMvc.perform(get("/movies?sort=posterKey")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
        verifyNoInteractions(movieService);
    }

    @Test
    void getMovieById_returns200Or404Or400() throws Exception {
        when(movieService.getMovieById(1L)).thenReturn(MOVIE);
        when(movieService.getMovieById(9L)).thenThrow(new ResourceNotFoundException("Movie not found with id: 9"));

        mockMvc.perform(get("/movies/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(get("/movies/9")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie not found with id: 9"));
        mockMvc.perform(get("/movies/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void createMovie_valid_returns201() throws Exception {
        when(movieService.createMovie(any())).thenReturn(MOVIE);

        mockMvc.perform(post("/movies").contentType(MediaType.APPLICATION_JSON).content("""
                {"title": "Dune", "durationMinutes": 155, "releaseDate": "2027-01-01"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createMovie_invalid_returns400WithEveryFieldError() throws Exception {
        mockMvc.perform(post("/movies").contentType(MediaType.APPLICATION_JSON).content("""
                {"title": " ", "durationMinutes": 0}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.durationMinutes").exists())
                .andExpect(jsonPath("$.errors.releaseDate").exists());
        verifyNoInteractions(movieService);
    }

    @Test
    void createMovie_textLongerThanColumn_returns400() throws Exception {
        String tooLong = "a".repeat(256);

        mockMvc.perform(post("/movies").contentType(MediaType.APPLICATION_JSON).content("""
                {"title": "%s", "posterKey": "%s", "durationMinutes": 1, "releaseDate": "2027-01-01"}"""
                .formatted(tooLong, tooLong)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.posterKey").exists());
    }

    @Test
    void updateMovie_requiresStatus() throws Exception {
        String body = "{\"title\": \"Dune\", \"durationMinutes\": 155, \"releaseDate\": \"2027-01-01\"%s}";
        when(movieService.updateMovie(eq(1L), any())).thenReturn(MOVIE);

        mockMvc.perform(put("/movies/1").contentType(MediaType.APPLICATION_JSON).content(body.formatted("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").exists());
        mockMvc.perform(put("/movies/1").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted(", \"status\": \"ENDED\"")))
                .andExpect(status().isOk());
    }

    @Test
    void deleteMovie_returns204() throws Exception {
        mockMvc.perform(delete("/movies/1")).andExpect(status().isNoContent());
        verify(movieService).deleteMovie(1L);
    }
}
