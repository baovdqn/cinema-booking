package com.billy.cinema_booking.service;

import java.util.List;

import com.billy.cinema_booking.dto.response.MovieResponse;

public interface MovieService {
    List<MovieResponse> getAllMovies();
    // - getMovieById(id)
    // - createMovie(request)
    // - updateMovie(id, request)
    // - deleteMovie(id)

}
