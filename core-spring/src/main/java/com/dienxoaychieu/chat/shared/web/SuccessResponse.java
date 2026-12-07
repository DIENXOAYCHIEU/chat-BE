package com.dienxoaychieu.chat.shared.web;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record SuccessResponse<T>(
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    int status,

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    String message,

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    T data,

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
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
