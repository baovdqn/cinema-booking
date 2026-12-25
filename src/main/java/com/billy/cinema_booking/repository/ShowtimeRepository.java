package com.billy.cinema_booking.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.entity.Showtime;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    /**
     * Suất đầu tiên trong phòng chồng lên khoảng [newStart, newEnd).
     * Hai khoảng chồng nhau khi: start cũ < end mới VÀ end cũ > start mới.
     */
    Optional<Showtime> findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
            Long roomId, Instant newEnd, Instant newStart);

    boolean existsByRoomIdAndEndTimeAfter(Long roomId, Instant time);

    boolean existsByRoomCinemaIdAndEndTimeAfter(Long cinemaId, Instant time);
}
