package com.billy.cinema_booking.controller;

import java.util.Set;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.common.PageableValidator;
import com.billy.cinema_booking.dto.request.CinemaRequest;
import com.billy.cinema_booking.dto.response.CinemaResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.service.CinemaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Cinema", description = "Quản lý rạp chiếu phim trong hệ thống")
@RestController
@RequestMapping("/cinemas")
@RequiredArgsConstructor
public class CinemaController {
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "city", "createdAt", "updatedAt");

    private final CinemaService cinemaService;

    @Operation(summary = "Lấy danh sách rạp", description = "Trả về danh sách rạp đang hoạt động (có phân trang)")
    @GetMapping
    public PageResponse<CinemaResponse> getAllCinemas(
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        PageableValidator.validateSort(pageable.getSort(), SORTABLE_FIELDS);
        return cinemaService.getAllCinemas(pageable);
    }

    @Operation(summary = "Lấy thông tin rạp theo ID", description = "Trả về chi tiết một rạp chiếu phim")
    @GetMapping("/{id}")
    public CinemaResponse getCinemaById(@PathVariable Long id) {
        return cinemaService.getCinemaById(id);
    }

    @Operation(summary = "Thêm mới rạp", description = "Tạo mới một rạp chiếu phim vào hệ thống")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CinemaResponse createCinema(@Valid @RequestBody CinemaRequest request) {
        return cinemaService.createCinema(request);
    }

    @Operation(summary = "Cập nhật thông tin rạp", description = "Cập nhật thông tin rạp theo ID")
    @PutMapping("/{id}")
    public CinemaResponse updateCinema(@PathVariable Long id, @Valid @RequestBody CinemaRequest request) {
        return cinemaService.updateCinema(id, request);
    }

    @Operation(summary = "Xóa rạp", description = "Ngừng hoạt động rạp theo ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCinema(@PathVariable Long id) {
        cinemaService.deleteCinema(id);
        return ResponseEntity.noContent().build();
    }
}
