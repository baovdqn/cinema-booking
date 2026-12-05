package com.billy.cinema_booking.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billy.cinema_booking.dto.request.MovieRequest;
import com.billy.cinema_booking.dto.request.UpdateMovieRequest;
import com.billy.cinema_booking.dto.response.MovieResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.MovieRepository;
import com.billy.cinema_booking.service.MovieService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {
    private final MovieRepository movieRepository;

    @Override
    public PageResponse<MovieResponse> getAllMovies(List<MovieStatus> status, Pageable pageable) {
        Page<Movie> movies = (status == null || status.isEmpty())
                ? movieRepository.findAll(pageable)
                : movieRepository.findByStatusIn(status, pageable);
        return PageResponse.from(movies.map(MovieResponse::from));
    }

    @Override
    public MovieResponse getMovieById(Long id) {
        Movie movie = findMovieOrThrow(id);
        return MovieResponse.from(movie);
    }

    private Movie findMovieOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
    }

    @Override
    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        Instant now = Instant.now();
        Movie movie = new Movie();
        movie.setTitle(request.title());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setReleaseDate(request.releaseDate());
        movie.setPosterKey(request.posterKey());
        movie.setStatus(request.status() != null ? request.status() : MovieStatus.COMING_SOON);
        movie.setCreatedAt(now);
        movie.setUpdatedAt(now);
        return MovieResponse.from(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public MovieResponse updateMovie(Long id, UpdateMovieRequest request) {
        Movie movie = findMovieOrThrow(id);
        movie.setTitle(request.title());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setReleaseDate(request.releaseDate());
        movie.setPosterKey(request.posterKey());
        movie.setUpdatedAt(Instant.now());
        movie.setStatus(request.status());
        return MovieResponse.from(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = findMovieOrThrow(id);
        movie.setStatus(MovieStatus.ENDED);
        movie.setUpdatedAt(Instant.now());
        movieRepository.save(movie);
    }

}
