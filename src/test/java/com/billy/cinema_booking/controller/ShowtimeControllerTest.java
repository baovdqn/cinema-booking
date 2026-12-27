package com.billy.cinema_booking.controller;

import static org.mockito.ArgumentMatchers.any;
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
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatMapResponse;
import com.billy.cinema_booking.entity.SeatType;
import com.billy.cinema_booking.service.ShowtimeService;

@WebMvcTest(ShowtimeController.class)
class ShowtimeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShowtimeService showtimeService;

    @Test
    void createShowtime_convertsOffsetToUtc_andReturns201() throws Exception {
        Instant start = Instant.parse("2030-01-30T12:00:00Z");
        when(showtimeService.createShowtime(any()))
                .thenReturn(new ShowtimeResponse(9L, 1L, 2L, start, start, start, start));

        create("2030-01-30T19:00:00+07:00", "{\"VIP\": 120000}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.startTime").value("2030-01-30T12:00:00Z"));
        verify(showtimeService).createShowtime(
                new CreateShowtimeRequest(1L, 2L, start, Map.of(SeatType.VIP, 120_000L)));
    }

    @Test
    void createShowtime_withoutTimeZone_returns400() throws Exception {
        create("2030-01-30T19:00:00", "{\"VIP\": 120000}").andExpect(status().isBadRequest());
        verifyNoInteractions(showtimeService);
    }

    @Test
    void createShowtime_pastStartTimeOrBadPrice_returns400WithFieldErrors() throws Exception {
        create("2020-01-30T19:00:00+07:00", "{\"VIP\": 0}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.startTime").value("Giờ chiếu phải ở tương lai"))
                .andExpect(jsonPath("$.errors['prices[VIP]']").value("Giá vé phải lớn hơn 0"));
        create("2030-01-30T19:00:00+07:00", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.prices").exists());
        verifyNoInteractions(showtimeService);
    }

    @Test
    void getSchedule_bindsFilters_andDefaultsToStartTimeOrder() throws Exception {
        PageRequest defaultPage = PageRequest.of(0, 20, Sort.by("startTime"));
        when(showtimeService.getSchedule(1L, null, LocalDate.of(2030, 1, 30), defaultPage))
                .thenReturn(new PageResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/showtimes?movieId=1&date=2030-01-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void getSchedule_invalidParameters_return400InStandardFormat() throws Exception {
        for (String url : List.of("/showtimes", "/showtimes?movieId=1&date=30-01-2030", "/showtimes?movieId=1&sort=id")) {
            mockMvc.perform(get(url))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").exists());
        }
        verifyNoInteractions(showtimeService);
    }

    @Test
    void getById_andSeatMap_return200() throws Exception {
        when(showtimeService.getShowtimeById(9L)).thenReturn(
                new ShowtimeResponse(9L, 1L, 2L, Instant.EPOCH, Instant.EPOCH, Instant.EPOCH, Instant.EPOCH));
        when(showtimeService.getSeatMap(9L)).thenReturn(new ShowtimeSeatMapResponse(9L, List.of()));

        mockMvc.perform(get("/showtimes/9")).andExpect(status().isOk()).andExpect(jsonPath("$.roomId").value(2));
        mockMvc.perform(get("/showtimes/9/seats")).andExpect(status().isOk())
                .andExpect(jsonPath("$.showtimeId").value(9));
    }

    @Test
    void updateShowtime_passesIdAndBodyToService() throws Exception {
        Instant start = Instant.parse("2030-01-30T12:00:00Z");

        mockMvc.perform(put("/showtimes/9").contentType(MediaType.APPLICATION_JSON).content("""
                        {"movieId": 1, "roomId": 2, "startTime": "2030-01-30T19:00:00+07:00", "prices": {"VIP": 120000}}"""))
                .andExpect(status().isOk());

        verify(showtimeService).updateShowtime(9L,
                new CreateShowtimeRequest(1L, 2L, start, Map.of(SeatType.VIP, 120_000L)));
    }

    @Test
    void updateShowtime_invalidBody_returns400() throws Exception {
        mockMvc.perform(put("/showtimes/9").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(showtimeService);
    }

    @Test
    void deleteShowtime_returns204() throws Exception {
        mockMvc.perform(delete("/showtimes/9")).andExpect(status().isNoContent());
        verify(showtimeService).deleteShowtime(9L);
    }

    private ResultActions create(String startTime, String prices) throws Exception {
        String body = """
                {"movieId": 1, "roomId": 2, "startTime": "%s", "prices": %s}""".formatted(startTime, prices);
        return mockMvc.perform(post("/showtimes").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
