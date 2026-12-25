package com.billy.cinema_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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

    // Một câu DELETE. Derived deleteByShowtimeId sẽ SELECT hết rồi DELETE từng dòng.
    @Modifying
    @Query("delete from ShowtimeSeat s where s.showtimeId = :showtimeId")
    int deleteAllByShowtimeId(Long showtimeId);
}
