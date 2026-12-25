package com.billy.cinema_booking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.entity.Seat;
import com.billy.cinema_booking.entity.SeatType;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Integer> {
    boolean existsByRoomId(Long roomId);

    // Sắp theo id = thứ tự admin khai báo. Sắp theo seatRow thì hàng "AA" sẽ đứng trước "B".
    List<Seat> findByRoomIdOrderByIdAsc(Long roomId);

    @Query("select distinct s.seatType from Seat s where s.room.id = :roomId and s.isActive = true")
    List<SeatType> findActiveSeatTypes(Long roomId);
}
