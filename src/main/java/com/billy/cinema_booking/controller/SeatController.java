package com.billy.cinema_booking.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.dto.request.CreateSeatLayoutRequest;
import com.billy.cinema_booking.dto.request.UpdateSeatRequest;
import com.billy.cinema_booking.dto.response.SeatMapResponse;
import com.billy.cinema_booking.dto.response.SeatResponse;
import com.billy.cinema_booking.service.SeatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Seat", description = "Quản lý sơ đồ ghế của phòng chiếu")
@RestController
@RequiredArgsConstructor
public class SeatController {
    private final SeatService seatService;

    @Operation(summary = "Tạo sơ đồ ghế", description = "Tạo toàn bộ ghế của phòng trong một lần. Phòng đã có ghế thì trả 409")
    @PostMapping("/rooms/{roomId}/seats")
    @ResponseStatus(HttpStatus.CREATED)
    public SeatMapResponse createSeatLayout(
            @PathVariable Long roomId,
            @Valid @RequestBody CreateSeatLayoutRequest request) {
        return seatService.createSeatLayout(roomId, request);
    }

    @Operation(summary = "Lấy sơ đồ ghế", description = "Trả về ghế của phòng nhóm theo hàng, kể cả ghế đang tắt")
    @GetMapping("/rooms/{roomId}/seats")
    public SeatMapResponse getSeatMap(@PathVariable Long roomId) {
        return seatService.getSeatMap(roomId);
    }

    @Operation(summary = "Cập nhật một ghế", description = "Đổi loại ghế hoặc bật/tắt ghế. Field không gửi thì giữ nguyên")
    @PatchMapping("/seats/{id}")
    public SeatResponse updateSeat(@PathVariable Integer id, @RequestBody UpdateSeatRequest request) {
        return seatService.updateSeat(id, request);
    }
}
