package com.dienxoaychieu.chat.common.enums;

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

    @Override
    public String toString() {
        return this.description;
    }
}
