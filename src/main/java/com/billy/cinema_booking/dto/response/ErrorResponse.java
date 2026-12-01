package com.billy.cinema_booking.dto.response;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
                int status,
                String error,
                String message,
                Instant timestamp,
                Map<String, String> errors) {
}
