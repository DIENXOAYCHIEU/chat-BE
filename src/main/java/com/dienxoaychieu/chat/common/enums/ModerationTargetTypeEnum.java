package com.dienxoaychieu.chat.common.enums;

public enum ModerationTargetTypeEnum {
    MESSAGE("Tin nhắn"),
    USER("Người dùng"),
    ROOM("Phòng trò chuyện");

    private final String description;

    ModerationTargetTypeEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}