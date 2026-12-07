package com.dienxoaychieu.chat.modules.message.api.dto;

public record TypingEventPayload(
        Long roomId,
        Long userId,
        String name
) {
}
