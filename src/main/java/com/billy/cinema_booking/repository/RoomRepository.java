package com.billy.cinema_booking.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.entity.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Page<Room> findByIsActiveTrueAndCinemaIsActiveTrue(Pageable pageable);

    Page<Room> findByCinemaIdAndIsActiveTrueAndCinemaIsActiveTrue(Long cinemaId, Pageable pageable);

    Optional<Room> findByIdAndIsActiveTrueAndCinemaIsActiveTrue(Long id);

    boolean existsByCinemaIdAndName(Long cinemaId, String name);

    boolean existsByCinemaIdAndNameAndIdNot(Long cinemaId, String name, Long id);
}
