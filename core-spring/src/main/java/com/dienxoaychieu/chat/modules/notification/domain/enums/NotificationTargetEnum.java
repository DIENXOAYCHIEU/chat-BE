package com.dienxoaychieu.chat.modules.notification.domain.enums;

import lombok.Getter;

@Getter
public enum NotificationTargetEnum {
    SPECIFIC("Người dùng cụ thể"),
    ALL("Toàn bộ người dùng"),
    ;

    private final String description;

    NotificationTargetEnum(String description) {
        this.description = description;
    }
}
