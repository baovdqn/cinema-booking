package com.billy.cinema_booking.service;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;

import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.ShowtimeListItemResponse;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatMapResponse;

public interface ShowtimeService {
    /** @param date ngày theo giờ rạp; null = hôm nay */
    PageResponse<ShowtimeListItemResponse> getSchedule(Long movieId, Long cinemaId, LocalDate date, Pageable pageable);

    ShowtimeSeatMapResponse getSeatMap(Long showtimeId);

    ShowtimeResponse getShowtimeById(Long id);

    ShowtimeResponse createShowtime(CreateShowtimeRequest request);

    ShowtimeResponse updateShowtime(Long id, CreateShowtimeRequest request);

    void deleteShowtime(Long id);
}
