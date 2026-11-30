package com.billy.cinema_booking.service;

import java.util.List;

import com.billy.cinema_booking.dto.request.MovieRequest;
import com.billy.cinema_booking.dto.response.MovieResponse;

public interface MovieService {
    List<MovieResponse> getAllMovies();

    MovieResponse getMovieById(Long id);

    MovieResponse createMovie(MovieRequest request);
    // updateMovie(id, request)
    // deleteMovie(id)

}
