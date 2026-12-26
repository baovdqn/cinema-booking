package com.billy.cinema_booking.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.SQLException;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.billy.cinema_booking.dto.response.ErrorResponse;

/** Lỗi 400/404/409 thông thường đã có trong các controller test; ở đây chỉ kiểm tra cách dịch lỗi từ DB. */
class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void knownUniqueConstraint_isConflict() {
        ResponseEntity<ErrorResponse> response = handle("23505", "uq_room_cinema_name");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().message()).contains("Tên phòng");
    }

    @Test
    void exclusionViolation_isConflict_evenWithoutConstraintName() {
        assertThat(handle("23P01", null).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void otherConstraint_isServerError_andDoesNotLeakDetails() {
        ResponseEntity<ErrorResponse> response = handle("23503", "fk_room_cinema");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().message()).isEqualTo("Đã xảy ra lỗi hệ thống");
    }

    private ResponseEntity<ErrorResponse> handle(String sqlState, String constraint) {
        SQLException sqlException = new SQLException("secret detail", sqlState);
        return handler.handleDataIntegrityViolation(new DataIntegrityViolationException("wrapped",
                new ConstraintViolationException("secret detail", sqlException, constraint)));
    }
}
