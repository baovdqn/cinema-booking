package com.billy.cinema_booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CinemaRequest(
                @NotBlank(message = "Tên rạp không được để trống") @Size(max = 255, message = "Tên rạp không được vượt quá 255 ký tự") String name,
                @NotBlank(message = "Tên thành phố không được để trống") @Size(max = 100, message = "Tên thành phố không được vượt quá 100 ký tự") String city,
                @NotBlank(message = "Địa chỉ rạp không được để trống") @Size(max = 500, message = "Địa chỉ rạp không được vượt quá 500 ký tự") String address,
                Boolean isActive) {
}
