package com.billy.cinema_booking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.dto.request.MovieRequest;
import com.billy.cinema_booking.dto.response.MovieResponse;
import com.billy.cinema_booking.service.impl.MovieServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Movie", description = "Quản lý phim trong hệ thống")
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {
    private final MovieServiceImpl movieServiceImpl;

    @Operation(summary = "Lấy danh sách tất cả các phim", description = "Trả về danh sách phim hiện có trong hệ thống")
    @GetMapping
    public List<MovieResponse> getAllMovies() {
        return movieServiceImpl.getAllMovies();
    }

    @Operation(summary = "Lấy thông tin phim", description = "Trả về thông tin phim hiện có trong hệ thống")
    @GetMapping("/{id}")
    public MovieResponse getMovieById(@PathVariable Long id) {
        return movieServiceImpl.getMovieById(id);
    }

    @Operation(summary = "Thêm mới phim", description = "Thêm phim mới vào hệ thống")
    @PostMapping
    public MovieResponse createMovie(@Valid @RequestBody MovieRequest request) {
        return movieServiceImpl.createMovie(request);
    }

    // TODO: Chuyển sang inject MovieService thay vì gọi trực tiếp MovieRepository
    // TODO: Viết API GET /movies/{id} - Lấy chi tiết phim theo ID
    // TODO: Viết API POST /movies - Thêm mới phim (sử dụng CreateMovieRequest và
    // @Valid)
    // TODO: Viết API PUT /movies/{id} - Cập nhật thông tin phim (sử dụng
    // UpdateMovieRequest và @Valid)
    // TODO: Viết API DELETE /movies/{id} - Xóa hoặc ngừng chiếu phim theo ID
    // TODO: Gắn các annotation Swagger (@Operation, @ApiResponses, @Parameter) cho
    // từng endpoint
}
