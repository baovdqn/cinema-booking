package com.billy.cinema_booking.controller;

import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.common.PageableValidator;
import com.billy.cinema_booking.dto.request.MovieRequest;
import com.billy.cinema_booking.dto.request.UpdateMovieRequest;
import com.billy.cinema_booking.dto.response.MovieResponse;
import com.billy.cinema_booking.dto.response.PageResponse;
import com.billy.cinema_booking.entity.MovieStatus;
import com.billy.cinema_booking.service.MovieService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Movie", description = "Quản lý phim trong hệ thống")
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "title", "releaseDate", "durationMinutes", "createdAt", "updatedAt");

    private final MovieService movieService;

    @Operation(summary = "Lấy danh sách phim", description = "Trả về danh sách phim hiện có hoặc lọc theo trạng thái (có phân trang)")
    @GetMapping
    public PageResponse<MovieResponse> getAllMovies(
            @RequestParam(required = false) List<MovieStatus> status,
            @ParameterObject @PageableDefault(size = 10, sort = "updatedAt") Pageable pageable) {
        PageableValidator.validateSort(pageable.getSort(), SORTABLE_FIELDS);
        return movieService.getAllMovies(status, pageable);
    }

    @Operation(summary = "Lấy thông tin phim", description = "Trả về thông tin phim hiện có trong hệ thống")
    @GetMapping("/{id}")
    public MovieResponse getMovieById(@PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    @Operation(summary = "Thêm mới phim", description = "Thêm phim mới vào hệ thống")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieResponse createMovie(@Valid @RequestBody MovieRequest request) {
        return movieService.createMovie(request);
    }

    @Operation(summary = "Cập nhật thông tin phim", description = "Cập nhật thông tin phim hiện có trong hệ thống")
    @PutMapping("/{id}")
    public MovieResponse updateMovie(@PathVariable Long id, @Valid @RequestBody UpdateMovieRequest request) {
        return movieService.updateMovie(id, request);
    }

    @Operation(summary = "Xóa phim", description = "Xóa phim hiện có trong hệ thống")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}
