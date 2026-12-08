package com.dienxoaychieu.chat.modules.message.domain.enums;

import lombok.Getter;

@Getter
public enum MessageTypeEnum {
    TEXT("Văn bản"),
    IMAGE("Hình ảnh"),
    VIDEO("Video"),
    AUDIO("Âm thanh"),
    FILE("Tệp đính kèm"),
    SYSTEM("Thông báo hệ thống"),
    ;

    private final String description;

    MessageTypeEnum(String description) {
        this.description = description;
    }
}
