package com.billy.cinema_booking.dto.response;

/** Trạng thái ghế trả cho client. Trạng thái "đang giữ" sẽ được ghép từ Redis ở Phase 4. */
public enum ShowtimeSeatStatus {
    AVAILABLE,
    SOLD
}
