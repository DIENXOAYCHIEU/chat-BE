package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import java.util.Optional;
import lombok.Getter;

// Danh sách các loại sự kiện inbound hợp lệ nhận từ Go Realtime Gateway qua Redis Stream (chat:inbound)
@Getter
public enum InboundEventType {
    MESSAGE("Gửi tin nhắn mới"),
    TYPING_START("Bắt đầu nhập văn bản"),
    TYPING_STOP("Dừng nhập văn bản"),
    READ_RECEIPT("Đánh dấu đã đọc tin nhắn"),
    PING("Giữ kết nối và cập nhật trạng thái trực tuyến");

    private final String description;

    InboundEventType(String description) {
        this.description = description;
    }

    public static Optional<InboundEventType> fromRaw(String rawEvent) {
        if (rawEvent == null || rawEvent.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(InboundEventType.valueOf(rawEvent.trim().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
