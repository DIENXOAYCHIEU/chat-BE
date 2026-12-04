package com.dienxoaychieu.chat.core.enums;

public enum RoleEnum {
    DEV("Nhà phát triển"),
    ADMIN("Quản trị viên"),
    USER("Người dùng"),
    ;

    private final String description;

    RoleEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }

}
