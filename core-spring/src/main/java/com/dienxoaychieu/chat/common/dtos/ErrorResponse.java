package com.dienxoaychieu.chat.common.dtos;

import java.time.LocalDateTime;

public record ErrorResponse(
    int status,
    String error,
    String message,
    Object details,
    LocalDateTime timestamp
) {
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, null, LocalDateTime.now());
    }

    public ErrorResponse(int status, String error, String message, Object details) {
        this(status, error, message, details, LocalDateTime.now());
    }
}
