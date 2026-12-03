package com.dienxoaychieu.chat.common.enums;

import lombok.Getter;

@Getter
public enum VerificationTypeEnum {
    EMAIL_VERIFICATION("Xác thực email đăng ký"),
    PASSWORD_RESET("Đặt lại mật khẩu"),
    SET_PASSWORD("Thiết lập mật khẩu lần đầu"),
    ;

    private final String description;

    VerificationTypeEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}
