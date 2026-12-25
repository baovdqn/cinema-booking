package com.billy.cinema_booking.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dữ liệu yêu cầu tạo sơ đồ ghế cho một phòng")
public record CreateSeatLayoutRequest(
        @NotEmpty(message = "Sơ đồ phải có ít nhất 1 hàng ghế")
        @Size(max = 26, message = "Sơ đồ có tối đa 26 hàng ghế")
        @Schema(description = "Các hàng ghế, theo thứ tự từ màn hình trở ra")
        List<@NotNull(message = "Hàng ghế không được null") @Valid SeatRowRequest> rows) {
}
