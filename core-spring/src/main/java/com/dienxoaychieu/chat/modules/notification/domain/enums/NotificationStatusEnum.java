package com.dienxoaychieu.chat.modules.notification.domain.enums;

import lombok.Getter;

@Getter
public enum NotificationStatusEnum {
    NONE("Không yêu cầu"),
    PENDING("Đang chờ xác nhận"),
    ACCEPTED("Đã chấp nhận"),
    REJECTED("Đã từ chối"),
    CANCELED("Đã hủy"),
    ;

    private final String description;

    NotificationStatusEnum(String description) {
        this.description = description;
    }
}
