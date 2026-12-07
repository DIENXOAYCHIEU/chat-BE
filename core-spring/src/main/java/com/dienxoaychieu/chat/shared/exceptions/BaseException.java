package com.dienxoaychieu.chat.shared.exceptions;

import com.dienxoaychieu.chat.shared.web.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

// Ngoại lệ nghiệp vụ gốc mang HTTP status và ErrorCode chuẩn hóa (SOLID SRP/LSP)
@Getter
public abstract class BaseException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final ErrorCode errorCode;

    protected BaseException(HttpStatus httpStatus, ErrorCode errorCode, String message) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }
}
