package com.billy.cinema_booking.dto.request;

import com.billy.cinema_booking.entity.SeatType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Một hàng ghế trong sơ đồ")
public record SeatRowRequest(
        @NotBlank(message = "Tên hàng không được để trống")
        @Size(max = 10, message = "Tên hàng không được vượt quá 10 ký tự")
        @Schema(description = "Tên hàng ghế (tự chuyển thành chữ hoa)", example = "A")
        String row,

        @NotNull(message = "Số ghế không được để trống")
        @Min(value = 1, message = "Mỗi hàng phải có ít nhất 1 ghế")
        @Max(value = 50, message = "Mỗi hàng có tối đa 50 ghế")
        @Schema(description = "Số ghế trong hàng, đánh số từ 1", example = "15")
        Integer seatCount,

        @NotNull(message = "Loại ghế không được để trống")
        @Schema(description = "Loại ghế của cả hàng", example = "STANDARD")
        SeatType seatType) {
}
