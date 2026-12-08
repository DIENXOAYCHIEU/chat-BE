package com.dienxoaychieu.chat.modules.moderation.domain.enums;

import lombok.Getter;

@Getter
public enum ModerationActionEnum {
    NONE("Không áp dụng hình phạt"),
    WARN_USER("Gửi thông báo cảnh cáo"),
    DELETE_MESSAGE("Gỡ tin nhắn vi phạm"),
    LOCK_USER("Khóa tài khoản người dùng"),
    LOCK_ROOM("Khóa phòng trò chuyện");

    private final String description;

    ModerationActionEnum(String description) {
        this.description = description;
    }
}
