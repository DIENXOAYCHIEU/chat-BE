package com.dienxoaychieu.chat.dtos.message;

public record TypingEventPayload(
        Long roomId,
        Long userId,
        String name
) {
}
