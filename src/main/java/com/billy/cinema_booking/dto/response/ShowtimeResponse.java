package com.billy.cinema_booking.dto.response;

import java.time.Instant;

import com.billy.cinema_booking.entity.Showtime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Thông tin suất chiếu")
public record ShowtimeResponse(
        @Schema(description = "ID suất chiếu", example = "1") Long id,
        @Schema(description = "ID phim", example = "1") Long movieId,
        @Schema(description = "ID phòng chiếu", example = "1") Long roomId,
        @Schema(description = "Giờ bắt đầu (UTC)") Instant startTime,
        @Schema(description = "Giờ kết thúc (UTC) = giờ bắt đầu + thời lượng phim") Instant endTime,
        @Schema(description = "Thời gian tạo") Instant createdAt,
        @Schema(description = "Thời gian cập nhật gần nhất") Instant updatedAt) {

    public static ShowtimeResponse from(Showtime showtime) {
        return new ShowtimeResponse(
                showtime.getId(),
                showtime.getMovie().getId(),
                showtime.getRoom().getId(),
                showtime.getStartTime(),
                showtime.getEndTime(),
                showtime.getCreatedAt(),
                showtime.getUpdatedAt());
    }
}
