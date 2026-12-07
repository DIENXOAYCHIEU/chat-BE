package com.dienxoaychieu.chat.shared.web;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Mã lỗi nghiệp vụ chuẩn do Spring Boot trả về cho Frontend")
public enum ErrorCode {
    BAD_REQUEST,
    VALIDATION_FAILED,
    TYPE_MISMATCH,
    FILE_TOO_LARGE,
    INVALID_CREDENTIALS,
    UNAUTHORIZED,
    FORBIDDEN,
    ACCESS_DENIED,
    RESOURCE_NOT_FOUND,
    DUPLICATE_RESOURCE,
    INTERNAL_SERVER_ERROR
}
