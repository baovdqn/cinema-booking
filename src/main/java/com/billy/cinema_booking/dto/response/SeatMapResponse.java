package com.billy.cinema_booking.dto.response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.billy.cinema_booking.entity.Seat;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sơ đồ ghế của phòng, nhóm theo hàng")
public record SeatMapResponse(
        @Schema(description = "ID phòng chiếu", example = "1") Long roomId,
        @Schema(description = "Tổng số ghế, kể cả ghế đang tắt", example = "150") int totalSeats,
        List<Row> rows) {

    @Schema(name = "SeatMapRow", description = "Một hàng ghế")
    public record Row(
            @Schema(description = "Tên hàng ghế", example = "A") String row,
            List<SeatResponse> seats) {
    }

    /** Giữ nguyên thứ tự của {@code seats}: hàng nào gặp trước thì đứng trước. */
    public static SeatMapResponse from(Long roomId, List<Seat> seats) {
        // groupingBy mặc định dùng HashMap nên sẽ mất thứ tự hàng, vì vậy phải chỉ định LinkedHashMap.
        Map<String, List<SeatResponse>> seatsByRow = seats.stream()
                .map(SeatResponse::from)
                .collect(Collectors.groupingBy(SeatResponse::seatRow, LinkedHashMap::new, Collectors.toList()));
        List<Row> rows = seatsByRow.entrySet().stream()
                .map(entry -> new Row(entry.getKey(), entry.getValue()))
                .toList();
        return new SeatMapResponse(roomId, seats.size(), rows);
    }
}
