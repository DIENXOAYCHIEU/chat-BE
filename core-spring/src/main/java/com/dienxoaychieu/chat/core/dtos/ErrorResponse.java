package com.dienxoaychieu.chat.core.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Cấu trúc phản hồi lỗi chuẩn thống nhất cho toàn bộ REST API")
public record ErrorResponse(
    @Schema(description = "HTTP status code", example = "400")
    int status,

    @Schema(description = "Tên trạng thái HTTP", example = "Bad Request")
    String error,

    @Schema(description = "Mã lỗi nghiệp vụ chuẩn hóa để FE xử lý", example = "VALIDATION_FAILED")
    ErrorCode errorCode,

    @Schema(description = "Thông báo lỗi chi tiết cho người dùng", example = "Dữ liệu đầu vào không hợp lệ")
    String message,

    @Schema(description = "Chi tiết lỗi theo từng trường (Map<String, String>) hoặc danh sách lỗi")
    Object details,

    @Schema(description = "Thời điểm phát sinh lỗi")
    LocalDateTime timestamp
) {
    public ErrorResponse(int status, String error, String message) {
        this(status, error, defaultErrorCode(status), message, null, LocalDateTime.now());
    }

    public ErrorResponse(int status, String error, String message, Object details) {
        this(status, error, defaultErrorCode(status), message, details, LocalDateTime.now());
    }

    public ErrorResponse(int status, String error, ErrorCode errorCode, String message) {
        this(status, error, errorCode, message, null, LocalDateTime.now());
    }

    public ErrorResponse(int status, String error, ErrorCode errorCode, String message, Object details) {
        this(status, error, errorCode, message, details, LocalDateTime.now());
    }

    private static ErrorCode defaultErrorCode(int status) {
        return switch (status) {
            case 400 -> ErrorCode.BAD_REQUEST;
            case 401 -> ErrorCode.UNAUTHORIZED;
            case 403 -> ErrorCode.FORBIDDEN;
            case 404 -> ErrorCode.RESOURCE_NOT_FOUND;
            case 409 -> ErrorCode.DUPLICATE_RESOURCE;
            default -> ErrorCode.INTERNAL_SERVER_ERROR;
        };
    }
}
