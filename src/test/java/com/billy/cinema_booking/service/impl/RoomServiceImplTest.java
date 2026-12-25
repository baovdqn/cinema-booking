package com.billy.cinema_booking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import com.billy.cinema_booking.dto.request.CreateRoomRequest;
import com.billy.cinema_booking.dto.request.UpdateRoomRequest;
import com.billy.cinema_booking.dto.response.RoomResponse;
import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.CinemaRepository;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.ShowtimeRepository;

/** Việc chặn tắt phòng khi còn suất chiếu nằm ở DeactivateWithShowtimeTest. */
@ExtendWith(MockitoExtension.class)
class RoomServiceImplTest {
    private static final PageRequest PAGE = PageRequest.of(0, 10);

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private CinemaRepository cinemaRepository;
    @Mock
    private ShowtimeRepository showtimeRepository;

    @InjectMocks
    private RoomServiceImpl roomService;

    private Cinema cinema;
    private Room room;

    @BeforeEach
    void setUp() {
        cinema = new Cinema();
        cinema.setId(1L);
        room = new Room();
        room.setId(2L);
        room.setName("R1");
        room.setCinema(cinema);
        lenient().when(cinemaRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(cinema));
        lenient().when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(room));
        lenient().when(roomRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void getAllRooms_choosesQueryByCinemaFilter() {
        when(roomRepository.findByIsActiveTrueAndCinemaIsActiveTrue(PAGE)).thenReturn(new PageImpl<>(List.of()));
        when(roomRepository.findByCinemaIdAndIsActiveTrueAndCinemaIsActiveTrue(1L, PAGE))
                .thenReturn(new PageImpl<>(List.of(room)));

        assertThat(roomService.getAllRooms(null, PAGE).data()).isEmpty();
        assertThat(roomService.getAllRooms(1L, PAGE).data()).extracting(RoomResponse::name).containsExactly("R1");
    }

    @Test
    void createRoom_trimsName_andIsActiveByDefault() {
        RoomResponse result = roomService.createRoom(new CreateRoomRequest("  R2 ", 1L, null));

        assertThat(result.name()).isEqualTo("R2");
        assertThat(result.cinemaId()).isEqualTo(1L);
        assertThat(result.isActive()).isTrue();
        assertThat(roomService.createRoom(new CreateRoomRequest("R3", 1L, false)).isActive()).isFalse();
    }

    @Test
    void createRoom_unknownOrInactiveCinema_isUnprocessable() {
        assertRejected(HttpStatus.UNPROCESSABLE_CONTENT,
                () -> roomService.createRoom(new CreateRoomRequest("R2", 9L, null)));
    }

    @Test
    void createRoom_duplicateNameAfterTrim_isConflict() {
        when(roomRepository.existsByCinemaIdAndName(1L, "R1")).thenReturn(true);

        assertRejected(HttpStatus.CONFLICT, () -> roomService.createRoom(new CreateRoomRequest(" R1", 1L, null)));
    }

    @Test
    void updateRoom_nameOfAnotherRoom_isConflict() {
        when(roomRepository.existsByCinemaIdAndNameAndIdNot(1L, "R9", 2L)).thenReturn(true);

        assertRejected(HttpStatus.CONFLICT, () -> roomService.updateRoom(2L, new UpdateRoomRequest("R9", null)));
        assertThat(room.getName()).isEqualTo("R1");
    }

    @Test
    void updateRoom_canRename_andReactivate() {
        room.setIsActive(false);

        assertThat(roomService.updateRoom(2L, new UpdateRoomRequest("R5", null)).isActive()).isFalse();
        RoomResponse result = roomService.updateRoom(2L, new UpdateRoomRequest("R5", true));

        assertThat(result.name()).isEqualTo("R5");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void unknownId_throwsNotFound() {
        assertThatThrownBy(() -> roomService.getRoomById(9L)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> roomService.deleteRoom(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    private void assertRejected(HttpStatus status, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.getStatus()).isEqualTo(status));
        verify(roomRepository, never()).save(any());
    }
}
