package com.billy.cinema_booking.dto.request;

import java.time.LocalDate;

import com.billy.cinema_booking.entity.MovieStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MovieRequest(
        @NotBlank(message = "Tên phim không được để trống") String title,
        @NotNull(message = "Thời lượng không được để trống") @Min(value = 1, message = "Thời lượng phải lớn hơn 0 phút") Integer durationMinutes,

        @NotNull(message = "Ngày phát hành không được để trống") LocalDate releaseDate,

        String posterKey,
        MovieStatus status) {

}
