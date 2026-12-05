package com.billy.cinema_booking.repository;

import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    Page<Movie> findByStatusIn(Collection<MovieStatus> statuses, Pageable pageable);
}
