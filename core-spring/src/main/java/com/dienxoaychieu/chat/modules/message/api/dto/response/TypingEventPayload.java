package com.dienxoaychieu.chat.modules.message.api.dto.response;

public record TypingEventPayload(
        Long roomId,
        Long userId,
        String name
) {
}
