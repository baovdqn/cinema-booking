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
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.billy.cinema_booking.dto.response.CinemaResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.service.CinemaService;

@WebMvcTest(CinemaController.class)
class CinemaControllerTest {
    private static final String VALID_BODY = """
            {"name": "C", "address": "a", "city": "HN"}""";
    private static final CinemaResponse CINEMA = new CinemaResponse(1L, "C", "a", "HN", true, Instant.EPOCH,
            Instant.EPOCH);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CinemaService cinemaService;

    @Test
    void getAll_usesDefaultPaging_andRejectsUnknownSortField() throws Exception {
        when(cinemaService.getAllCinemas(PageRequest.of(0, 10, Sort.by("id"))))
                .thenReturn(new PageResponse<>(List.of(CINEMA), 0, 10, 1, 1));

        mockMvc.perform(get("/cinemas")).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(1));
        mockMvc.perform(get("/cinemas?sort=isActive")).andExpect(status().isBadRequest());
    }

    @Test
    void getById_returns200Or404() throws Exception {
        when(cinemaService.getCinemaById(1L)).thenReturn(CINEMA);
        when(cinemaService.getCinemaById(9L)).thenThrow(new ResourceNotFoundException("not found"));

        mockMvc.perform(get("/cinemas/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(get("/cinemas/9")).andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_andUpdate_returns200() throws Exception {
        when(cinemaService.createCinema(any())).thenReturn(CINEMA);
        when(cinemaService.updateCinema(eq(1L), any())).thenReturn(CINEMA);

        mockMvc.perform(post("/cinemas").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/cinemas/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void createAndUpdate_invalidBody_return400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/cinemas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.city").exists());
        mockMvc.perform(put("/cinemas/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
        verifyNoInteractions(cinemaService);
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/cinemas/1")).andExpect(status().isNoContent());
        verify(cinemaService).deleteCinema(1L);
    }
}
