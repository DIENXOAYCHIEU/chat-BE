package com.dienxoaychieu.chat.modules.moderation.domain.enums;

import lombok.Getter;

@Getter
public enum ModerationTargetTypeEnum {
    MESSAGE("Tin nhắn"),
    USER("Người dùng"),
    ROOM("Phòng trò chuyện");

    private final String description;

    ModerationTargetTypeEnum(String description) {
        this.description = description;
    }
}
