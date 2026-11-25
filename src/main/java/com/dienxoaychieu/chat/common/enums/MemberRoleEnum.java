package com.dienxoaychieu.chat.common.enums;

import lombok.Getter;

@Getter
public enum MemberRoleEnum {
    ADMIN("Quản trị viên nhóm"),
    MEMBER("Thành viên"),
    ;

    private final String description;

    MemberRoleEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}
