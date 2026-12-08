package com.billy.cinema_booking.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.entity.Cinema;

@Repository
public interface CinemaRepository extends JpaRepository<Cinema, Long> {
    Page<Cinema> findByIsActiveTrue(Pageable pageable);

    Optional<Cinema> findByIdAndIsActiveTrue(Long id);
}
