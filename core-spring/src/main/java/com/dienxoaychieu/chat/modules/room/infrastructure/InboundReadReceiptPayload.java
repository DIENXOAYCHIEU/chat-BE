package com.dienxoaychieu.chat.modules.room.infrastructure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Payload sự kiện đã đọc tin nhắn từ Redis Stream chat:inbound
@JsonIgnoreProperties(ignoreUnknown = true)
public record InboundReadReceiptPayload(
        Long lastReadMessageId
) {}
