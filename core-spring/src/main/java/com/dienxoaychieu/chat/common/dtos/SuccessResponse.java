package com.dienxoaychieu.chat.common.dtos;

import java.time.LocalDateTime;

public record SuccessResponse<T>(
    int status,
    String message,
    T data,
    LocalDateTime timestamp
) {
    public static <T> SuccessResponse<T> success(T data) {
        return new SuccessResponse<>(200, "Success", data, LocalDateTime.now());
    }

    public static <T> SuccessResponse<T> success(String message, T data) {
        return new SuccessResponse<>(200, message, data, LocalDateTime.now());
    }

    public static <T> SuccessResponse<T> created(String message, T data) {
        return new SuccessResponse<>(201, message, data, LocalDateTime.now());
    }

    public static SuccessResponse<Void> ok(String message) {
        return new SuccessResponse<>(200, message, null, LocalDateTime.now());
    }
}
