package com.billy.cinema_booking.dto.request;

import java.time.LocalDate;

import com.billy.cinema_booking.entity.MovieStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovieRequest(
        @NotBlank(message = "Tên phim không được để trống") @Size(max = 255, message = "Tên phim không được vượt quá 255 ký tự") String title,
        @NotNull(message = "Thời lượng không được để trống") @Min(value = 1, message = "Thời lượng phải lớn hơn 0 phút") Integer durationMinutes,

        @NotNull(message = "Ngày phát hành không được để trống") LocalDate releaseDate,

        @Size(max = 255, message = "Key poster không được vượt quá 255 ký tự") String posterKey,
        MovieStatus status) {

}
