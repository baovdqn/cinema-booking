package com.billy.cinema_booking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.billy.cinema_booking.dto.request.MovieRequest;
import com.billy.cinema_booking.dto.request.UpdateMovieRequest;
import com.billy.cinema_booking.dto.response.MovieResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.MovieRepository;

@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {
    private static final LocalDate RELEASE = LocalDate.of(2027, 1, 1);
    private static final Pageable PAGE = PageRequest.of(1, 2);

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieServiceImpl movieService;

    @Test
    void getAllMovies_withoutStatus_returnsEveryMovieWithPageInfo() {
        when(movieRepository.findAll(PAGE)).thenReturn(new PageImpl<>(List.of(aMovie()), PAGE, 3));

        PageResponse<MovieResponse> result = movieService.getAllMovies(List.of(), PAGE);

        assertThat(result.data()).extracting(MovieResponse::title).containsExactly("Dune");
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.totalElements()).isEqualTo(3);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(movieService.getAllMovies(null, PAGE)).isEqualTo(result);
    }

    @Test
    void getAllMovies_withStatus_filtersInDatabase() {
        List<MovieStatus> statuses = List.of(MovieStatus.NOW_SHOWING);
        when(movieRepository.findByStatusIn(statuses, PAGE)).thenReturn(new PageImpl<>(List.of(aMovie())));

        assertThat(movieService.getAllMovies(statuses, PAGE).data()).hasSize(1);
        verify(movieRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void createMovie_withoutStatus_defaultsToComingSoon() {
        when(movieRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        MovieResponse result = movieService.createMovie(new MovieRequest("Dune", 155, RELEASE, "p.jpg", null));

        assertThat(result.status()).isEqualTo(MovieStatus.COMING_SOON);
        assertThat(result.posterKey()).isEqualTo("p.jpg");
        assertThat(result.createdAt()).isNotNull().isEqualTo(result.updatedAt());
    }

    @Test
    void createMovie_keepsRequestedStatus() {
        when(movieRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(movieService.createMovie(new MovieRequest("Dune", 155, RELEASE, null, MovieStatus.NOW_SHOWING))
                .status()).isEqualTo(MovieStatus.NOW_SHOWING);
    }

    @Test
    void updateMovie_replacesFields_butKeepsCreatedAt() {
        Movie movie = aMovie();
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(movie)).thenReturn(movie);

        MovieResponse result = movieService.updateMovie(1L,
                new UpdateMovieRequest("Dune 2", 166, RELEASE.plusDays(1), null, MovieStatus.NOW_SHOWING));

        assertThat(result.title()).isEqualTo("Dune 2");
        assertThat(result.durationMinutes()).isEqualTo(166);
        assertThat(result.posterKey()).isNull();
        assertThat(result.createdAt()).isEqualTo(Instant.EPOCH);
        assertThat(result.updatedAt()).isAfter(Instant.EPOCH);
    }

    @Test
    void deleteMovie_isSoftDelete() {
        Movie movie = aMovie();
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        movieService.deleteMovie(1L);

        assertThat(movie.getStatus()).isEqualTo(MovieStatus.ENDED);
        verify(movieRepository, never()).delete(any());
    }

    @Test
    void unknownId_throwsNotFound() {
        assertThatThrownBy(() -> movieService.getMovieById(9L)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> movieService.deleteMovie(9L)).isInstanceOf(ResourceNotFoundException.class);
        verify(movieRepository, never()).save(any());
    }

    private static Movie aMovie() {
        Movie movie = new Movie();
        movie.setTitle("Dune");
        movie.setDurationMinutes(155);
        movie.setReleaseDate(RELEASE);
        movie.setPosterKey("old.jpg");
        movie.setCreatedAt(Instant.EPOCH);
        movie.setUpdatedAt(Instant.EPOCH);
        return movie;
    }
}
