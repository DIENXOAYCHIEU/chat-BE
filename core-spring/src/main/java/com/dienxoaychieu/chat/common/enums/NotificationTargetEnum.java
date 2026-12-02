package com.dienxoaychieu.chat.common.enums;

public enum NotificationTargetEnum {
    SPECIFIC("Người dùng cụ thể"),
    ALL("Toàn bộ người dùng"),
    ;

    private final String description;

    NotificationTargetEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}
