package com.billy.cinema_booking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.billy.cinema_booking.dto.response.ShowtimeSeatResponse;
import com.billy.cinema_booking.entity.ShowtimeSeat;
import com.billy.cinema_booking.entity.ShowtimeSeatId;

@Repository
public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, ShowtimeSeatId> {
    /**
     * Sinh mỗi ghế đang hoạt động của phòng thành một dòng, bằng một câu SQL duy nhất.
     * Không dùng saveAll: id gán sẵn nên Spring Data gọi merge(), mỗi ghế tốn thêm một câu SELECT.
     * Loại ghế không có giá sẽ thành NULL và bị NOT NULL chặn lại, không lọt vào DB.
     *
     * @return số ghế đã sinh
     */
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO showtime_seat (showtime_id, seat_id, status, price)
            SELECT :showtimeId, s.id, 0,
                   CASE s.seat_type
                       WHEN 'STANDARD' THEN CAST(:standardPrice AS BIGINT)
                       WHEN 'VIP'      THEN CAST(:vipPrice AS BIGINT)
                       WHEN 'COUPLE'   THEN CAST(:couplePrice AS BIGINT)
                   END
            FROM seat s
            WHERE s.room_id = :roomId AND s.is_active
            """)
    int insertActiveSeats(Long showtimeId, Long roomId, Long standardPrice, Long vipPrice, Long couplePrice);

    /** Sơ đồ ghế của suất, theo thứ tự hàng admin đã khai báo. ShowtimeSeat không có quan hệ JPA nên join bằng id. */
    @Query("""
            select new com.billy.cinema_booking.dto.response.ShowtimeSeatResponse(
                s.id, s.seatRow, s.seatNumber, s.seatType, ss.price, ss.status)
            from ShowtimeSeat ss join Seat s on s.id = ss.seatId
            where ss.showtimeId = :showtimeId
            order by s.id
            """)
    List<ShowtimeSeatResponse> findSeatMap(Long showtimeId);

    boolean existsByShowtimeIdAndStatus(Long showtimeId, Short status);

    // Một câu DELETE. Derived deleteByShowtimeId sẽ SELECT hết rồi DELETE từng dòng.
    @Modifying
    @Query("delete from ShowtimeSeat s where s.showtimeId = :showtimeId")
    int deleteAllByShowtimeId(Long showtimeId);
}
