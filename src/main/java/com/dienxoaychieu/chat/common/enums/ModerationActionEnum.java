package com.dienxoaychieu.chat.common.enums;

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

    @Override
    public String toString() {
        return this.description;
    }
}