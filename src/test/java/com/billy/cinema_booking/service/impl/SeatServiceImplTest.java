package com.billy.cinema_booking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.billy.cinema_booking.dto.request.CreateSeatLayoutRequest;
import com.billy.cinema_booking.dto.request.SeatRowRequest;
import com.billy.cinema_booking.dto.request.UpdateSeatRequest;
import com.billy.cinema_booking.dto.response.SeatMapResponse;
import com.billy.cinema_booking.dto.response.SeatResponse;
import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.entity.Seat;
import com.billy.cinema_booking.entity.SeatType;
import com.billy.cinema_booking.exception.BadRequestException;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.SeatRepository;

@ExtendWith(MockitoExtension.class)
class SeatServiceImplTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private SeatServiceImpl seatService;

    @Test
    void createSeatLayout_generatesSeatsPerRow_andKeepsDeclaredOrder() {
        when(roomRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(aRoom(true, true)));
        when(seatRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        SeatMapResponse result = seatService.createSeatLayout(1L, layout(
                new SeatRowRequest("B", 3, SeatType.STANDARD),
                new SeatRowRequest(" aa ", 2, SeatType.COUPLE)));

        assertThat(result.totalSeats()).isEqualTo(5);
        assertThat(result.rows()).extracting(SeatMapResponse.Row::row).containsExactly("B", "AA");
        assertThat(result.rows().get(0).seats()).extracting(SeatResponse::seatNumber).containsExactly(1, 2, 3);
        assertThat(result.rows().get(1).seats()).extracting(SeatResponse::seatType).containsOnly(SeatType.COUPLE);
    }

    @Test
    void createSeatLayout_roomAlreadyHasSeats_throwsConflict() {
        when(roomRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(aRoom(true, true)));
        when(seatRepository.existsByRoomId(1L)).thenReturn(true);

        assertThatThrownBy(() -> seatService.createSeatLayout(1L, layout(new SeatRowRequest("A", 1, SeatType.VIP))))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(seatRepository, never()).saveAll(anyList());
    }

    @Test
    void createSeatLayout_duplicateRowIgnoringCase_throwsBadRequest() {
        when(roomRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(aRoom(true, true)));

        assertThatThrownBy(() -> seatService.createSeatLayout(1L, layout(
                new SeatRowRequest("A", 1, SeatType.STANDARD),
                new SeatRowRequest("a ", 1, SeatType.VIP))))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("'A'");
        verify(seatRepository, never()).saveAll(anyList());
    }

    @Test
    void createSeatLayout_inactiveRoomOrCinema_throwsNotFound() {
        CreateSeatLayoutRequest request = layout(new SeatRowRequest("A", 1, SeatType.STANDARD));
        when(roomRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(aRoom(false, true)), Optional.of(aRoom(true, false)));

        assertThatThrownBy(() -> seatService.createSeatLayout(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> seatService.createSeatLayout(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(seatRepository);
    }

    @Test
    void getSeatMap_inactiveOrUnknownRoom_throwsNotFound() {
        assertThatThrownBy(() -> seatService.getSeatMap(1L)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(seatRepository);
    }

    @Test
    void getSeatMap_includesInactiveSeats() {
        Seat broken = new Seat();
        broken.setSeatRow("A");
        broken.setIsActive(false);
        when(roomRepository.findByIdAndIsActiveTrueAndCinemaIsActiveTrue(1L))
                .thenReturn(Optional.of(aRoom(true, true)));
        when(seatRepository.findByRoomIdOrderByIdAsc(1L)).thenReturn(List.of(broken));

        assertThat(seatService.getSeatMap(1L).totalSeats()).isEqualTo(1);
    }

    @Test
    void updateSeat_unknownSeat_throwsNotFound() {
        assertThatThrownBy(() -> seatService.updateSeat(7, new UpdateSeatRequest(SeatType.VIP, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateSeat_onlyChangesFieldsThatWereSent() {
        Seat seat = new Seat();
        seat.setSeatType(SeatType.VIP);
        when(seatRepository.findById(7)).thenReturn(Optional.of(seat));

        SeatResponse result = seatService.updateSeat(7, new UpdateSeatRequest(null, false));

        assertThat(result.isActive()).isFalse();
        assertThat(result.seatType()).isEqualTo(SeatType.VIP);
    }

    @Test
    void updateSeat_emptyBody_throwsBadRequest() {
        assertThatThrownBy(() -> seatService.updateSeat(7, new UpdateSeatRequest(null, null)))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(seatRepository);
    }

    private static CreateSeatLayoutRequest layout(SeatRowRequest... rows) {
        return new CreateSeatLayoutRequest(List.of(rows));
    }

    private static Room aRoom(boolean roomActive, boolean cinemaActive) {
        Cinema cinema = new Cinema();
        cinema.setIsActive(cinemaActive);
        Room room = new Room();
        room.setId(1L);
        room.setCinema(cinema);
        room.setIsActive(roomActive);
        return room;
    }
}
