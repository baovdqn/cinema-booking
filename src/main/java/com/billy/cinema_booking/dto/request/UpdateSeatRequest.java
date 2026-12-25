package com.billy.cinema_booking.dto.request;

import com.billy.cinema_booking.entity.SeatType;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dữ liệu cập nhật một phần của ghế: field không gửi thì giữ nguyên")
public record UpdateSeatRequest(
        @Schema(description = "Loại ghế", example = "VIP")
        SeatType seatType,

        @Schema(description = "false = ghế hỏng hoặc đang bảo trì", example = "false")
        Boolean isActive) {
}
