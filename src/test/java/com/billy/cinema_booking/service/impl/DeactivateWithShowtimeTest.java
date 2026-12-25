package com.billy.cinema_booking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.billy.cinema_booking.dto.request.CinemaRequest;
import com.billy.cinema_booking.dto.request.UpdateRoomRequest;
import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.repository.CinemaRepository;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.ShowtimeRepository;

/** Không được tắt rạp hoặc phòng khi còn suất chiếu chưa kết thúc, dù bằng DELETE hay PUT. */
@ExtendWith(MockitoExtension.class)
class DeactivateWithShowtimeTest {
    @Mock
    private CinemaRepository cinemaRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private ShowtimeRepository showtimeRepository;

    @InjectMocks
    private RoomServiceImpl roomService;
    @InjectMocks
    private CinemaServiceImpl cinemaService;

    @Test
    void room_withUnfinishedShowtime_staysActive() {
        Room room = new Room();
        room.setCinema(new Cinema());
        when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(room));
        when(showtimeRepository.existsByRoomIdAndEndTimeAfter(eq(2L), any())).thenReturn(true);

        assertConflict(() -> roomService.deleteRoom(2L));
        assertConflict(() -> roomService.updateRoom(2L, new UpdateRoomRequest("R", false)));
        assertThat(room.getIsActive()).isTrue();
    }

    @Test
    void cinema_withUnfinishedShowtime_staysActive_andLocksRoomsBeforeChecking() {
        Cinema cinema = new Cinema();
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(showtimeRepository.existsByRoomCinemaIdAndEndTimeAfter(eq(1L), any())).thenReturn(true);

        assertConflict(() -> cinemaService.deleteCinema(1L));
        InOrder order = inOrder(roomRepository, showtimeRepository);
        order.verify(roomRepository).findByCinemaIdForUpdate(1L);
        order.verify(showtimeRepository).existsByRoomCinemaIdAndEndTimeAfter(eq(1L), any());

        assertConflict(() -> cinemaService.updateCinema(1L, new CinemaRequest("C", "a", "HN", false)));
        assertThat(cinema.getIsActive()).isTrue();
    }

    @Test
    void room_withoutUnfinishedShowtime_isDeactivated() {
        Room room = new Room();
        when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(room));

        roomService.deleteRoom(2L);

        assertThat(room.getIsActive()).isFalse();
    }

    private static void assertConflict(ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }
}
