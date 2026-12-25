package com.billy.cinema_booking.dto.response;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Một suất trong lịch chiếu, kèm phòng và rạp để hiển thị ngay")
public record ShowtimeListItemResponse(
        @Schema(description = "ID suất chiếu", example = "1") Long id,
        @Schema(description = "Giờ bắt đầu (UTC)") Instant startTime,
        @Schema(description = "Giờ kết thúc (UTC)") Instant endTime,
        @Schema(description = "ID phòng chiếu", example = "1") Long roomId,
        @Schema(description = "Tên phòng chiếu", example = "Phòng IMAX 01") String roomName,
        @Schema(description = "ID rạp", example = "1") Long cinemaId,
        @Schema(description = "Tên rạp", example = "Billy Cinema Hà Nội") String cinemaName) {
}
