package com.billy.cinema_booking.service;

import org.springframework.data.domain.Pageable;

import com.billy.cinema_booking.dto.request.CreateRoomRequest;
import com.billy.cinema_booking.dto.request.UpdateRoomRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.RoomResponse;

public interface RoomService {
    PageResponse<RoomResponse> getAllRooms(Long cinemaId, Pageable pageable);

    RoomResponse getRoomById(Long id);

    RoomResponse createRoom(CreateRoomRequest request);

    RoomResponse updateRoom(Long id, UpdateRoomRequest request);

    void deleteRoom(Long id);
}
