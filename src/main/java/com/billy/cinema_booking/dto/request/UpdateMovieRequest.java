package com.billy.cinema_booking.dto.request;

import java.time.LocalDate;

import com.billy.cinema_booking.entity.MovieStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dữ liệu yêu cầu cập nhật thông tin phim")
public record UpdateMovieRequest(
        @NotBlank(message = "Tên phim không được để trống")
        @Size(max = 255, message = "Tên phim không được vượt quá 255 ký tự")
        @Schema(description = "Tiêu đề phim", example = "Avatar: Dòng chảy của nước")
        String title,

        @NotNull(message = "Thời lượng không được để trống")
        @Min(value = 1, message = "Thời lượng phải lớn hơn 0 phút")
        @Schema(description = "Thời lượng phim (phút)", example = "192")
        Integer durationMinutes,

        @NotNull(message = "Ngày phát hành không được để trống")
        @Schema(description = "Ngày khởi chiếu", example = "2026-12-16")
        LocalDate releaseDate,

        @Size(max = 255, message = "Key poster không được vượt quá 255 ký tự")
        @Schema(description = "Key lưu ảnh poster", example = "posters/avatar-2.jpg")
        String posterKey,

        @NotNull(message = "Trạng thái phim không được để trống")
        @Schema(description = "Trạng thái phim", example = "NOW_SHOWING")
        MovieStatus status) {
}
