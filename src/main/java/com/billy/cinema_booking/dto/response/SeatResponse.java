package com.billy.cinema_booking.dto.response;

import com.billy.cinema_booking.entity.Seat;
import com.billy.cinema_booking.entity.SeatType;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Thông tin một ghế")
public record SeatResponse(
        @Schema(description = "ID ghế", example = "1") Integer id,
        @Schema(description = "Tên hàng ghế", example = "A") String seatRow,
        @Schema(description = "Số ghế trong hàng", example = "5") Integer seatNumber,
        @Schema(description = "Loại ghế", example = "STANDARD") SeatType seatType,
        @Schema(description = "Ghế có đang sử dụng được không", example = "true") Boolean isActive) {

    public static SeatResponse from(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getSeatRow(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.getIsActive());
    }
}
