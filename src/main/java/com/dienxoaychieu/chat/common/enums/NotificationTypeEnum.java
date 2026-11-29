package com.dienxoaychieu.chat.common.enums;

public enum NotificationTypeEnum {
    FRIEND_REQUEST("Lời mời kết bạn"),
    FRIEND_ACCEPTED("Chấp nhận kết bạn"),
    GROUP_INVITE("Lời mời vào nhóm"),
    NEW_MESSAGE("Tin nhắn mới"),
    MENTION("Nhắc đến bạn"),
    ADMIN_ANNOUNCEMENT("Thông báo từ quản trị viên"),
    SYSTEM("Thông báo hệ thống"),
    ;

    private final String description;

    NotificationTypeEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}
