package com.billy.cinema_booking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dữ liệu yêu cầu tạo mới phòng chiếu")
public record CreateRoomRequest(
        @NotBlank(message = "Tên phòng không được để trống")
        @Size(max = 100, message = "Tên phòng không được vượt quá 100 ký tự")
        @Schema(description = "Tên phòng chiếu", example = "Phòng IMAX 01")
        String name,

        @NotNull(message = "ID rạp không được để trống")
        @Schema(description = "ID của rạp chứa phòng chiếu", example = "1")
        Long cinemaId,

        @Schema(description = "Trạng thái hoạt động của phòng", example = "true")
        Boolean isActive) {
}
