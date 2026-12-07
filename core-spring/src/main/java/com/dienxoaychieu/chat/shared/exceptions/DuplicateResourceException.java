package com.dienxoaychieu.chat.shared.exceptions;

import com.dienxoaychieu.chat.shared.web.ErrorCode;
import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends BaseException {
    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, ErrorCode.DUPLICATE_RESOURCE, message);
    }
}
