package com.billy.cinema_booking.dto.response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sơ đồ ghế của một suất chiếu, nhóm theo hàng")
public record ShowtimeSeatMapResponse(
        @Schema(description = "ID suất chiếu", example = "1") Long showtimeId,
        List<Row> rows) {

    @Schema(name = "ShowtimeSeatMapRow", description = "Một hàng ghế trong suất chiếu")
    public record Row(
            @Schema(description = "Tên hàng ghế", example = "A") String row,
            List<ShowtimeSeatResponse> seats) {
    }

    /** Giữ nguyên thứ tự của {@code seats}: hàng nào gặp trước thì đứng trước. */
    public static ShowtimeSeatMapResponse from(Long showtimeId, List<ShowtimeSeatResponse> seats) {
        List<Row> rows = seats.stream()
                .collect(Collectors.groupingBy(ShowtimeSeatResponse::seatRow, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> new Row(entry.getKey(), entry.getValue()))
                .toList();
        return new ShowtimeSeatMapResponse(showtimeId, rows);
    }
}
