package com.billy.cinema_booking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.entity.Room;

import jakarta.persistence.LockModeType;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Page<Room> findByIsActiveTrueAndCinemaIsActiveTrue(Pageable pageable);

    Page<Room> findByCinemaIdAndIsActiveTrueAndCinemaIsActiveTrue(Long cinemaId, Pageable pageable);

    Optional<Room> findByIdAndIsActiveTrueAndCinemaIsActiveTrue(Long id);

    /** SELECT ... FOR NO KEY UPDATE: giữ khóa dòng room tới khi transaction kết thúc. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(Long id);

    /** Khóa mọi phòng của rạp, theo thứ tự id để hai transaction không khóa chéo nhau (deadlock). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.cinema.id = :cinemaId order by r.id")
    List<Room> findByCinemaIdForUpdate(Long cinemaId);

    boolean existsByCinemaIdAndName(Long cinemaId, String name);

    boolean existsByCinemaIdAndNameAndIdNot(Long cinemaId, String name, Long id);
}
