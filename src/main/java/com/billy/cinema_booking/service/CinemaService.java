package com.billy.cinema_booking.service;

import org.springframework.data.domain.Pageable;

import com.billy.cinema_booking.dto.request.CinemaRequest;
import com.billy.cinema_booking.dto.response.CinemaResponse;
import com.billy.cinema_booking.dto.response.PageResponse;

public interface CinemaService {
    PageResponse<CinemaResponse> getAllCinemas(Pageable pageable);

    CinemaResponse getCinemaById(Long id);

    CinemaResponse createCinema(CinemaRequest request);

    CinemaResponse updateCinema(Long id, CinemaRequest request);

    void deleteCinema(Long id);
}
