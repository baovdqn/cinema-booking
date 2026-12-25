package com.billy.cinema_booking.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billy.cinema_booking.dto.request.CreateRoomRequest;
import com.billy.cinema_booking.dto.request.UpdateRoomRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.RoomResponse;
import com.billy.cinema_booking.entity.Cinema;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.CinemaRepository;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.service.RoomService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final CinemaRepository cinemaRepository;

    @Override
    public PageResponse<RoomResponse> getAllRooms(Long cinemaId, Pageable pageable) {
        Page<Room> rooms = (cinemaId == null)
                ? roomRepository.findByIsActiveTrueAndCinemaIsActiveTrue(pageable)
                : roomRepository.findByCinemaIdAndIsActiveTrueAndCinemaIsActiveTrue(cinemaId, pageable);
        return PageResponse.from(rooms.map(RoomResponse::from));
    }

    @Override
    public RoomResponse getRoomById(Long id) {
        Room room = roomRepository.findByIdAndIsActiveTrueAndCinemaIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        return RoomResponse.from(room);
    }

    @Override
    @Transactional
    public RoomResponse createRoom(CreateRoomRequest request) {
        Cinema cinema = findActiveCinemaOrThrow(request.cinemaId());
        String name = request.name().trim();
        ensureNameAvailable(cinema.getId(), name, null);

        Room room = new Room();
        room.setName(name);
        room.setCinema(cinema);
        if (request.isActive() != null) {
            room.setIsActive(request.isActive());
        }
        return RoomResponse.from(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponse updateRoom(Long id, UpdateRoomRequest request) {
        Room room = findRoomOrThrow(id);
        String name = request.name().trim();
        ensureNameAvailable(room.getCinema().getId(), name, id);

        room.setName(name);
        if (request.isActive() != null) {
            room.setIsActive(request.isActive());
        }
        return RoomResponse.from(roomRepository.save(room));
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room room = findRoomOrThrow(id);
        room.setIsActive(false);
        roomRepository.save(room);
    }

    private Room findRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }

    private Cinema findActiveCinemaOrThrow(Long cinemaId) {
        return cinemaRepository.findByIdAndIsActiveTrue(cinemaId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT,
                        "Rạp với id " + cinemaId + " không tồn tại hoặc đã ngừng hoạt động"));
    }

    private void ensureNameAvailable(Long cinemaId, String name, Long excludeRoomId) {
        boolean exists = (excludeRoomId == null)
                ? roomRepository.existsByCinemaIdAndName(cinemaId, name)
                : roomRepository.existsByCinemaIdAndNameAndIdNot(cinemaId, name, excludeRoomId);
        if (exists) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Phòng '" + name + "' đã tồn tại trong rạp " + cinemaId
                            + " (có thể đang ngừng hoạt động, hãy kích hoạt lại bằng PUT với isActive = true)");
        }
    }
}
