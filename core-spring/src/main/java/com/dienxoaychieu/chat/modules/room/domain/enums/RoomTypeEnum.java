package com.dienxoaychieu.chat.modules.room.domain.enums;

import lombok.Getter;

@Getter
public enum RoomTypeEnum {
    PRIVATE("Trò chuyện cá nhân"),
    GROUP("Trò chuyện nhóm"),
    ;

    private final String description;

    RoomTypeEnum(String description) {
        this.description = description;
    }
}
