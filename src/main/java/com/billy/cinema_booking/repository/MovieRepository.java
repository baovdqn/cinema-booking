package com.billy.cinema_booking.repository;

import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.entity.MovieStatus;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatusIn(Collection<MovieStatus> statuses);

}
