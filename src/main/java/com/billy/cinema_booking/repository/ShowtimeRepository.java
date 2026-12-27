package com.billy.cinema_booking.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.dto.response.ShowtimeListItemResponse;
import com.billy.cinema_booking.entity.Showtime;

import jakarta.persistence.LockModeType;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    /**
     * Suất đầu tiên trong phòng chồng lên khoảng [newStart, newEnd).
     * Hai khoảng chồng nhau khi: start cũ < end mới VÀ end cũ > start mới.
     */
    Optional<Showtime> findFirstByRoomIdAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
            Long roomId, Instant newEnd, Instant newStart);

    /** Như trên nhưng bỏ qua chính suất đang sửa. */
    Optional<Showtime> findFirstByRoomIdAndIdNotAndStartTimeBeforeAndEndTimeAfterOrderByStartTimeAsc(
            Long roomId, Long excludeId, Instant newEnd, Instant newStart);

    /** Khóa dòng suất chiếu để sửa và xóa cùng một suất phải chờ nhau. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Showtime s where s.id = :id")
    Optional<Showtime> findByIdForUpdate(Long id);

    /**
     * Lịch chiếu của một phim trong khoảng [from, to). cinemaId null = mọi rạp.
     * DTO projection lấy luôn tên phòng và rạp trong một câu SQL. Trả entity Showtime rồi gọi
     * getRoom().getCinema() sẽ gây N+1: 100 suất tốn 151 câu.
     */
    @Query("""
            select new com.billy.cinema_booking.dto.response.ShowtimeListItemResponse(
                s.id, s.startTime, s.endTime, r.id, r.name, c.id, c.name)
            from Showtime s join s.room r join r.cinema c
            where s.movie.id = :movieId
              and s.startTime >= :from and s.startTime < :to
              and (:cinemaId is null or c.id = :cinemaId)
            """)
    Page<ShowtimeListItemResponse> findSchedule(
            Long movieId, Long cinemaId, Instant from, Instant to, Pageable pageable);

    boolean existsByRoomIdAndEndTimeAfter(Long roomId, Instant time);

    boolean existsByRoomCinemaIdAndEndTimeAfter(Long cinemaId, Instant time);
}
