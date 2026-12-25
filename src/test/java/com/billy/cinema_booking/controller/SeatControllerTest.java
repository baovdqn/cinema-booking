package com.billy.cinema_booking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.billy.cinema_booking.dto.response.SeatMapResponse;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.service.SeatService;

@WebMvcTest(SeatController.class)
class SeatControllerTest {
    private static final String VALID_LAYOUT = """
            {"rows": [{"row": "A", "seatCount": 15, "seatType": "STANDARD"}]}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeatService seatService;

    @Test
    void createSeatLayout_valid_returns201() throws Exception {
        when(seatService.createSeatLayout(eq(1L), any())).thenReturn(new SeatMapResponse(1L, 15, List.of()));

        mockMvc.perform(post("/rooms/1/seats").contentType(MediaType.APPLICATION_JSON).content(VALID_LAYOUT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalSeats").value(15));
    }

    @Test
    void createSeatLayout_alreadyExists_returns409() throws Exception {
        when(seatService.createSeatLayout(eq(1L), any()))
                .thenThrow(new BusinessException(HttpStatus.CONFLICT, "đã có sơ đồ ghế"));

        mockMvc.perform(post("/rooms/1/seats").contentType(MediaType.APPLICATION_JSON).content(VALID_LAYOUT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("đã có sơ đồ ghế"));
    }

    @Test
    void createSeatLayout_invalidNestedRow_returns400WithFieldPath() throws Exception {
        String body = """
                {"rows": [{"row": "A", "seatCount": 51, "seatType": "STANDARD"}]}""";

        mockMvc.perform(post("/rooms/1/seats").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['rows[0].seatCount']").value("Mỗi hàng có tối đa 50 ghế"));
        verifyNoInteractions(seatService);
    }

    @Test
    void createSeatLayout_emptyRows_returns400() throws Exception {
        mockMvc.perform(post("/rooms/1/seats").contentType(MediaType.APPLICATION_JSON).content("{\"rows\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.rows").exists());
        verifyNoInteractions(seatService);
    }

    @Test
    void getSeatMap_returns200() throws Exception {
        when(seatService.getSeatMap(1L)).thenReturn(new SeatMapResponse(1L, 0, List.of()));

        mockMvc.perform(get("/rooms/1/seats")).andExpect(status().isOk()).andExpect(jsonPath("$.roomId").value(1));
    }

    @Test
    void updateSeat_unknownSeatType_returns400InStandardFormat() throws Exception {
        mockMvc.perform(patch("/seats/1").contentType(MediaType.APPLICATION_JSON).content("{\"seatType\": \"GOLD\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
        verifyNoInteractions(seatService);
    }
}
