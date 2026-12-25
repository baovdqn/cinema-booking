package com.billy.cinema_booking.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billy.cinema_booking.dto.request.CreateSeatLayoutRequest;
import com.billy.cinema_booking.dto.request.SeatRowRequest;
import com.billy.cinema_booking.dto.request.UpdateSeatRequest;
import com.billy.cinema_booking.dto.response.SeatMapResponse;
import com.billy.cinema_booking.dto.response.SeatResponse;
import com.billy.cinema_booking.entity.Room;
import com.billy.cinema_booking.entity.Seat;
import com.billy.cinema_booking.exception.BadRequestException;
import com.billy.cinema_booking.exception.BusinessException;
import com.billy.cinema_booking.exception.ResourceNotFoundException;
import com.billy.cinema_booking.repository.RoomRepository;
import com.billy.cinema_booking.repository.SeatRepository;
import com.billy.cinema_booking.service.SeatService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeatServiceImpl implements SeatService {
    private final SeatRepository seatRepository;
    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public SeatMapResponse createSeatLayout(Long roomId, CreateSeatLayoutRequest request) {
        // Khóa dòng room: 2 request tạo sơ đồ cùng lúc phải chờ nhau. Unique constraint không đủ,
        // vì 2 sơ đồ có tên hàng khác nhau sẽ cùng insert được và trộn vào một phòng.
        Room room = roomRepository.findByIdForUpdate(roomId)
                .filter(r -> r.getIsActive() && r.getCinema().getIsActive())
                .orElseThrow(() -> roomNotFound(roomId));
        if (seatRepository.existsByRoomId(roomId)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Phòng " + roomId + " đã có sơ đồ ghế, chỉ có thể sửa từng ghế");
        }
        List<Seat> seats = seatRepository.saveAll(buildSeats(room, request.rows()));
        return SeatMapResponse.from(roomId, seats);
    }

    @Override
    public SeatMapResponse getSeatMap(Long roomId) {
        if (roomRepository.findByIdAndIsActiveTrueAndCinemaIsActiveTrue(roomId).isEmpty()) {
            throw roomNotFound(roomId);
        }
        return SeatMapResponse.from(roomId, seatRepository.findByRoomIdOrderByIdAsc(roomId));
    }

    @Override
    @Transactional
    public SeatResponse updateSeat(Integer id, UpdateSeatRequest request) {
        if (request.seatType() == null && request.isActive() == null) {
            throw new BadRequestException("Cần gửi ít nhất một trong hai field: seatType, isActive");
        }
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + id));
        if (request.seatType() != null) {
            seat.setSeatType(request.seatType());
        }
        if (request.isActive() != null) {
            seat.setIsActive(request.isActive());
        }
        // Không cần save(): seat đang managed, Hibernate tự sinh UPDATE khi commit (dirty checking).
        return SeatResponse.from(seat);
    }

    private static List<Seat> buildSeats(Room room, List<SeatRowRequest> rows) {
        Set<String> usedRows = new HashSet<>();
        List<Seat> seats = new ArrayList<>();
        for (SeatRowRequest row : rows) {
            String rowName = row.row().trim().toUpperCase(Locale.ROOT);
            if (!usedRows.add(rowName)) {
                throw new BadRequestException("Hàng ghế '" + rowName + "' bị khai báo trùng");
            }
            for (int number = 1; number <= row.seatCount(); number++) {
                Seat seat = new Seat();
                seat.setRoom(room);
                seat.setSeatRow(rowName);
                seat.setSeatNumber(number);
                seat.setSeatType(row.seatType());
                seats.add(seat);
            }
        }
        return seats;
    }

    private static ResourceNotFoundException roomNotFound(Long roomId) {
        return new ResourceNotFoundException("Room not found with id: " + roomId);
    }
}
