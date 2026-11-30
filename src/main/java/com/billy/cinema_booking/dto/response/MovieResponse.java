package com.billy.cinema_booking.dto.response;

import java.time.Instant;
import java.time.LocalDate;

import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;

public record MovieResponse(
        Long id,
        String title,
        Integer durationMinutes,
        LocalDate releaseDate,
        String posterKey,
        MovieStatus status,
        Instant createdAt,
        Instant updatedAt) {
    public static MovieResponse from(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getPosterKey(),
                movie.getStatus(),
                movie.getCreatedAt(),
                movie.getUpdatedAt());
    }
}
