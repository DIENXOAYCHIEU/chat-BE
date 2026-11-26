package com.dienxoaychieu.chat.common.enums;

public enum MessageTypeEnum {
    TEXT("Văn bản"),
    IMAGE("Hình ảnh"),
    VIDEO("Video"),
    FILE("Tệp đính kèm"),
    SYSTEM("Thông báo hệ thống"),
    ;

    private final String description;

    MessageTypeEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }

}
