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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.RoomResponse;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.service.RoomService;

@WebMvcTest(RoomController.class)
class RoomControllerTest {
    private static final String VALID_BODY = """
            {"name": "R", "cinemaId": 1}""";
    private static final RoomResponse ROOM = new RoomResponse(1L, "R", 1L, true, Instant.EPOCH, Instant.EPOCH);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomService roomService;

    @Test
    void getAll_usesDefaultPaging_andRejectsUnknownSortField() throws Exception {
        when(roomService.getAllRooms(null, PageRequest.of(0, 10, Sort.by("id"))))
                .thenReturn(new PageResponse<>(List.of(ROOM), 0, 10, 1, 1));

        mockMvc.perform(get("/rooms")).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(1));
        mockMvc.perform(get("/rooms?sort=isActive")).andExpect(status().isBadRequest());
    }

    @Test
    void getById_returns200Or404() throws Exception {
        when(roomService.getRoomById(1L)).thenReturn(ROOM);
        when(roomService.getRoomById(9L)).thenThrow(new ResourceNotFoundException("not found"));

        mockMvc.perform(get("/rooms/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(get("/rooms/9")).andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_andUpdate_returns200() throws Exception {
        when(roomService.createRoom(any())).thenReturn(ROOM);
        when(roomService.updateRoom(eq(1L), any())).thenReturn(ROOM);

        mockMvc.perform(post("/rooms").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/rooms/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void createAndUpdate_invalidBody_return400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/rooms").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.cinemaId").exists());
        mockMvc.perform(put("/rooms/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
        verifyNoInteractions(roomService);
    }

    @Test
    void createRoom_businessError_keepsStatusAndMessageFromService() throws Exception {
        when(roomService.createRoom(any())).thenThrow(new BusinessException(HttpStatus.CONFLICT, "trùng tên"));

        mockMvc.perform(post("/rooms").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("trùng tên"));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/rooms/1")).andExpect(status().isNoContent());
        verify(roomService).deleteRoom(1L);
    }
}
