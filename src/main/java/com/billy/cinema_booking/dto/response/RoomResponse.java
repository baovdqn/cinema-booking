package com.billy.cinema_booking.dto.response;

import java.time.Instant;

import com.billy.cinema_booking.entity.Room;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Thông tin chi tiết phòng chiếu trả về")
public record RoomResponse(
        @Schema(description = "ID phòng chiếu", example = "1") Long id,
        @Schema(description = "Tên phòng chiếu", example = "Phòng IMAX 01") String name,
        @Schema(description = "ID rạp chiếu phim", example = "1") Long cinemaId,
        @Schema(description = "Trạng thái hoạt động", example = "true") Boolean isActive,
        @Schema(description = "Thời gian tạo") Instant createdAt,
        @Schema(description = "Thời gian cập nhật gần nhất") Instant updatedAt) {

    public static RoomResponse from(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getName(),
                room.getCinema().getId(),
                room.getIsActive(),
                room.getCreatedAt(),
                room.getUpdatedAt());
    }
}
