package com.billy.cinema_booking.dto.response;

import java.time.Instant;

import com.billy.cinema_booking.entity.Cinema;

public record CinemaResponse(
        Long id,
        String name,
        String address,
        String city,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt) {
    public static CinemaResponse from(Cinema cinema) {
        return new CinemaResponse(cinema.getId(), cinema.getName(), cinema.getAddress(), cinema.getCity(),
                cinema.getIsActive(), cinema.getCreatedAt(), cinema.getUpdatedAt());
    }
}
