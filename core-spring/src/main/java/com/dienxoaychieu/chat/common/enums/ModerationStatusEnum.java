package com.dienxoaychieu.chat.common.enums;

public enum ModerationStatusEnum {
    PENDING("Chờ xử lý"),
    CONFIRMED("Đã xác nhận vi phạm"),
    DISMISSED("Bỏ qua (Báo động giả)");

    private final String description;

    ModerationStatusEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}