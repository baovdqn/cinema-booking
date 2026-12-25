package com.billy.cinema_booking.dto.response;

import com.billy.cinema_booking.entity.SeatType;
import com.billy.cinema_booking.entity.ShowtimeSeat;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Một ghế trong một suất chiếu")
public record ShowtimeSeatResponse(
        @Schema(description = "ID ghế", example = "1") Integer seatId,
        @Schema(description = "Tên hàng ghế", example = "A") String seatRow,
        @Schema(description = "Số ghế trong hàng", example = "5") Integer seatNumber,
        @Schema(description = "Loại ghế", example = "STANDARD") SeatType seatType,
        @Schema(description = "Giá vé (VND)", example = "90000") Long price,
        @Schema(description = "Trạng thái ghế", example = "AVAILABLE") ShowtimeSeatStatus status) {

    /** Dùng cho DTO projection trong ShowtimeSeatRepository: DB lưu status bằng SMALLINT. */
    public ShowtimeSeatResponse(
            Integer seatId, String seatRow, Integer seatNumber, SeatType seatType, Long price, Short dbStatus) {
        this(seatId, seatRow, seatNumber, seatType, price,
                dbStatus == ShowtimeSeat.STATUS_SOLD ? ShowtimeSeatStatus.SOLD : ShowtimeSeatStatus.AVAILABLE);
    }
}
