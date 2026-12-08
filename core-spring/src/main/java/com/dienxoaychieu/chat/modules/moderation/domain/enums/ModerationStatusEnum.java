package com.dienxoaychieu.chat.modules.moderation.domain.enums;

import lombok.Getter;

@Getter
public enum ModerationStatusEnum {
    PENDING("Chờ xử lý"),
    CONFIRMED("Đã xác nhận vi phạm"),
    DISMISSED("Bỏ qua (Báo động giả)");

    private final String description;

    ModerationStatusEnum(String description) {
        this.description = description;
    }
}
