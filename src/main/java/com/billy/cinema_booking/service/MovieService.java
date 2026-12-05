package com.billy.cinema_booking.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.billy.cinema_booking.dto.request.MovieRequest;
import com.billy.cinema_booking.dto.request.UpdateMovieRequest;
import com.billy.cinema_booking.dto.response.MovieResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.entity.MovieStatus;

public interface MovieService {
    PageResponse<MovieResponse> getAllMovies(List<MovieStatus> status, Pageable pageable);

    MovieResponse getMovieById(Long id);

    MovieResponse createMovie(MovieRequest request);

    MovieResponse updateMovie(Long id, UpdateMovieRequest request);

    void deleteMovie(Long id);
}
