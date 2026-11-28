package com.billy.cinema_booking.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.billy.cinema_booking.entity.Movie;
import com.billy.cinema_booking.repository.MovieRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Movie", description = "Quản lý phim trong hệ thống")
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieRepository movieRepository;

    @Operation(summary = "Lấy danh sách tất cả các phim", description = "Trả về danh sách phim hiện có trong hệ thống")
    @GetMapping
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // TODO: Chuyển sang inject MovieService thay vì gọi trực tiếp MovieRepository
    // TODO: Viết API GET /movies/{id} - Lấy chi tiết phim theo ID
    // TODO: Viết API POST /movies - Thêm mới phim (sử dụng CreateMovieRequest và @Valid)
    // TODO: Viết API PUT /movies/{id} - Cập nhật thông tin phim (sử dụng UpdateMovieRequest và @Valid)
    // TODO: Viết API DELETE /movies/{id} - Xóa hoặc ngừng chiếu phim theo ID
    // TODO: Gắn các annotation Swagger (@Operation, @ApiResponses, @Parameter) cho từng endpoint
}
