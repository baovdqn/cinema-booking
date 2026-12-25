package com.billy.cinema_booking.service;

import com.billy.cinema_booking.dto.request.CreateSeatLayoutRequest;
import com.billy.cinema_booking.dto.request.UpdateSeatRequest;
import com.billy.cinema_booking.dto.response.SeatMapResponse;
import com.billy.cinema_booking.dto.response.SeatResponse;

public interface SeatService {
    SeatMapResponse createSeatLayout(Long roomId, CreateSeatLayoutRequest request);

    SeatMapResponse getSeatMap(Long roomId);

    SeatResponse updateSeat(Integer id, UpdateSeatRequest request);
}
