package com.billy.cinema_booking.exception;

import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.billy.cinema_booking.dto.response.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Unique constraint trong DB → message 409 trả cho client. */
    private static final Map<String, String> UNIQUE_CONSTRAINT_MESSAGES = Map.of(
            "uq_room_cinema_name", "Tên phòng đã tồn tại trong rạp (kể cả phòng đang ngừng hoạt động)",
            "uq_seat_room_row_number", "Ghế đã tồn tại trong phòng");

    /**
     * SQLSTATE exclusion_violation của Postgres. Hibernate không đọc được tên exclusion constraint (trả null)
     * nên phải nhận diện bằng mã lỗi. Hiện chỉ có một constraint loại này: ex_showtime_room_overlap.
     */
    private static final String EXCLUSION_VIOLATION = "23P01";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", "Dữ liệu đầu vào không hợp lệ", fieldErrors);
    }

    /** JSON hỏng, sai kiểu hoặc sai giá trị enum. Không trả ex.getMessage() vì lộ tên class nội bộ. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request",
                "Body không đọc được: JSON sai cú pháp hoặc có giá trị không hợp lệ", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("Giá trị không hợp lệ cho tham số '%s': %s", ex.getName(), ex.getValue());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", message, null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        String message = String.format("Thiếu tham số bắt buộc '%s'", ex.getParameterName());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", message, null);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReference(PropertyReferenceException ex) {
        String message = String.format("Không thể sắp xếp theo field '%s'", ex.getPropertyName());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", message, null);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), null);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        return buildErrorResponse(ex.getStatus(), ex.getStatus().getReasonPhrase(), ex.getMessage(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String constraint = findConstraintName(ex);
        String message = constraint == null ? null : UNIQUE_CONSTRAINT_MESSAGES.get(constraint);
        if (isExclusionViolation(ex)) {
            message = "Phòng đã có suất chiếu khác trong khung giờ này";
        }
        if (message != null) {
            return buildErrorResponse(HttpStatus.CONFLICT, "Conflict", message, null);
        }
        // NOT NULL / FK / CHECK bị vi phạm là bug của server, không phải lỗi của client
        log.error("Unexpected data integrity violation (constraint={})", constraint, ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "Đã xảy ra lỗi hệ thống", null);
    }

    private static boolean isExclusionViolation(DataIntegrityViolationException ex) {
        return ex.getMostSpecificCause() instanceof SQLException sql && EXCLUSION_VIOLATION.equals(sql.getSQLState());
    }

    private static String findConstraintName(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof ConstraintViolationException cve) {
                return cve.getConstraintName();
            }
        }
        return null;
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String error,
            String message,
            Map<String, String> errors) {
        ErrorResponse body = new ErrorResponse(status.value(), error, message, Instant.now(), errors);
        return ResponseEntity.status(status).body(body);
    }
}
