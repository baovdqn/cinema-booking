package com.billy.cinema_booking.service;

import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;

public interface ShowtimeService {
    ShowtimeResponse getShowtimeById(Long id);

    ShowtimeResponse createShowtime(CreateShowtimeRequest request);

    void deleteShowtime(Long id);
}
