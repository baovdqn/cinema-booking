package com.billy.cinema_booking.controller;

import java.time.LocalDate;
import java.util.Set;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.common.PageableValidator;
import com.billy.cinema_booking.dto.request.CreateShowtimeRequest;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.dto.response.ShowtimeListItemResponse;
import com.billy.cinema_booking.dto.response.ShowtimeResponse;
import com.billy.cinema_booking.dto.response.ShowtimeSeatMapResponse;
import com.billy.cinema_booking.service.ShowtimeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Showtime", description = "Quản lý suất chiếu")
@RestController
@RequestMapping("/showtimes")
@RequiredArgsConstructor
public class ShowtimeController {
    private static final Set<String> SORTABLE_FIELDS = Set.of("startTime");

    private final ShowtimeService showtimeService;

    @Operation(summary = "Lịch chiếu của một phim", description = "Các suất còn bán vé trong một ngày, sắp theo giờ chiếu. "
            + "date tính theo giờ Việt Nam, không gửi thì lấy hôm nay. Suất đóng bán trước giờ chiếu 15 phút")
    @GetMapping
    public PageResponse<ShowtimeListItemResponse> getSchedule(
            @RequestParam Long movieId,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @ParameterObject @PageableDefault(size = 20, sort = "startTime") Pageable pageable) {
        PageableValidator.validateSort(pageable.getSort(), SORTABLE_FIELDS);
        return showtimeService.getSchedule(movieId, cinemaId, date, pageable);
    }

    @Operation(summary = "Sơ đồ ghế của suất chiếu", description = "Giá và trạng thái từng ghế, nhóm theo hàng")
    @GetMapping("/{id}/seats")
    public ShowtimeSeatMapResponse getSeatMap(@PathVariable Long id) {
        return showtimeService.getSeatMap(id);
    }

    @Operation(summary = "Lấy thông tin suất chiếu", description = "Trả về một suất chiếu theo ID")
    @GetMapping("/{id}")
    public ShowtimeResponse getShowtimeById(@PathVariable Long id) {
        return showtimeService.getShowtimeById(id);
    }

    @Operation(summary = "Tạo suất chiếu", description = "Tạo suất chiếu và sinh sẵn trạng thái cho mọi ghế đang hoạt động của phòng. "
            + "Trùng giờ trong cùng phòng thì trả 409")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShowtimeResponse createShowtime(@Valid @RequestBody CreateShowtimeRequest request) {
        return showtimeService.createShowtime(request);
    }

    @Operation(summary = "Sửa suất chiếu", description = "Gửi lại toàn bộ thông tin, trạng thái ghế được sinh lại theo phòng và giá mới. "
            + "Suất đã đóng bán hoặc đã bán vé, hoặc trùng giờ trong phòng thì trả 409")
    @PutMapping("/{id}")
    public ShowtimeResponse updateShowtime(@PathVariable Long id, @Valid @RequestBody CreateShowtimeRequest request) {
        return showtimeService.updateShowtime(id, request);
    }

    @Operation(summary = "Xóa suất chiếu", description = "Xóa hẳn suất chiếu và trạng thái ghế của suất đó")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShowtime(@PathVariable Long id) {
        showtimeService.deleteShowtime(id);
    }
}
