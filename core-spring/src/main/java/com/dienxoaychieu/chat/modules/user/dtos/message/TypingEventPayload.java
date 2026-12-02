package com.dienxoaychieu.chat.modules.user.dtos.message;

public record TypingEventPayload(
        Long roomId,
        Long userId,
        String name
) {
}
