package com.dienxoaychieu.chat.modules.room.domain.enums;

import lombok.Getter;

@Getter
public enum MemberStatusEnum {
    PENDING("Chờ duyệt"),
    APPROVED("Đã tham gia"),
    REJECTED("Đã từ chối"),
    ;

    private final String description;

    MemberStatusEnum(String description) {
        this.description = description;
    }
}
