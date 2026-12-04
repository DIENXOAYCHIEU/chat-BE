package com.dienxoaychieu.chat.core.enums;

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

    @Override
    public String toString() {
        return this.description;
    }
}
