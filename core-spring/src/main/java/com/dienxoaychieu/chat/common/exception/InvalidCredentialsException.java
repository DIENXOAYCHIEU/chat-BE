package com.dienxoaychieu.chat.common.exception;

import com.dienxoaychieu.chat.common.web.ErrorCode;
import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends BaseException {
    public InvalidCredentialsException(String message) {
        super(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_CREDENTIALS, message);
    }
}
