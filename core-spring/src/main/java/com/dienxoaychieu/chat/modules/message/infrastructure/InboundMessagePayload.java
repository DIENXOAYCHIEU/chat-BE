package com.dienxoaychieu.chat.modules.message.infrastructure;

import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Objects;

// Payload sự kiện gửi tin nhắn từ Redis Stream chat:inbound
@JsonIgnoreProperties(ignoreUnknown = true)
public record InboundMessagePayload(
        String clientMessageId,
        String type,
        String content,
        Long replyToId,
        List<Long> mentionedUserIds
) {
    public MessageTypeEnum resolvedType() {
        if (type == null || type.isBlank()) {
            return MessageTypeEnum.TEXT;
        }
        return MessageTypeEnum.valueOf(type.trim().toUpperCase());
    }

    public List<Long> safeMentionedUserIds() {
        if (mentionedUserIds == null || mentionedUserIds.isEmpty()) {
            return List.of();
        }
        return mentionedUserIds.stream()
                .filter(Objects::nonNull)
                .toList();
    }
}
