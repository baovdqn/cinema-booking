package com.billy.cinema_booking.dto.request;

import java.time.Instant;
import java.util.Map;

import com.billy.cinema_booking.entity.SeatType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Dữ liệu yêu cầu tạo hoặc sửa suất chiếu")
public record CreateShowtimeRequest(
        @NotNull(message = "ID phim không được để trống")
        @Schema(description = "ID phim", example = "1")
        Long movieId,

        @NotNull(message = "ID phòng không được để trống")
        @Schema(description = "ID phòng chiếu", example = "1")
        Long roomId,

        @NotNull(message = "Giờ chiếu không được để trống")
        @Future(message = "Giờ chiếu phải ở tương lai")
        @Schema(description = "Giờ bắt đầu, bắt buộc có múi giờ", example = "2027-01-30T19:00:00+07:00")
        Instant startTime,

        @NotEmpty(message = "Bảng giá không được để trống")
        @Schema(description = "Giá vé (VND) theo loại ghế, phải đủ các loại ghế phòng đang có",
                example = "{\"STANDARD\": 90000, \"VIP\": 120000, \"COUPLE\": 200000}")
        Map<SeatType, @NotNull(message = "Giá vé không được để trống")
                      @Positive(message = "Giá vé phải lớn hơn 0") Long> prices) {
}
