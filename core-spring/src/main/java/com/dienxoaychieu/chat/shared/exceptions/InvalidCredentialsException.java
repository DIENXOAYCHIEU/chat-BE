package com.dienxoaychieu.chat.shared.exceptions;

import com.dienxoaychieu.chat.shared.web.ErrorCode;
import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends BaseException {
    public InvalidCredentialsException(String message) {
        super(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_CREDENTIALS, message);
    }
}
