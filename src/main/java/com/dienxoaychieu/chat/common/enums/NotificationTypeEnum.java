package com.dienxoaychieu.chat.common.enums;

import com.dienxoaychieu.chat.exceptions.BadRequestException;
import java.util.Arrays;

public enum NotificationTypeEnum {
    FRIEND_REQUEST("Lời mời kết bạn"),
    FRIEND_ACCEPTED("Chấp nhận kết bạn"),
    GROUP_INVITE("Lời mời vào nhóm"),
    NEW_MESSAGE("Tin nhắn mới"),
    MENTION("Nhắc đến bạn"),
    ADMIN_ANNOUNCEMENT("Thông báo từ quản trị viên"),
    SYSTEM("Thông báo hệ thống");

    private final String description;

    NotificationTypeEnum(String description) {
        this.description = description;
    }

    public static NotificationTypeEnum fromValue(String value) {
        return Arrays.stream(values())
                .filter(e -> e.name().equalsIgnoreCase(value.trim())
                        || e.description.equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Loại thông báo không hợp lệ: " + value));
    }

    @Override
    public String toString() {
        return this.description;
    }
}
