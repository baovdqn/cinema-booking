package com.billy.cinema_booking.repository;

import com.billy.cinema_booking.entity.ShowtimeSeat;
import com.billy.cinema_booking.entity.ShowtimeSeatId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, ShowtimeSeatId> {
}
