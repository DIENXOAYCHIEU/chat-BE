package com.dienxoaychieu.chat.common.exception;

import com.dienxoaychieu.chat.common.web.ErrorCode;
import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends BaseException {
    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, ErrorCode.DUPLICATE_RESOURCE, message);
    }
}
