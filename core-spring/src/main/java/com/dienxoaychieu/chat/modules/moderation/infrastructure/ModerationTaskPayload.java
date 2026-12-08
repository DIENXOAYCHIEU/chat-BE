package com.dienxoaychieu.chat.modules.moderation.infrastructure;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;

public record ModerationTaskPayload(
        Long messageId,
        Long roomId,
        Long senderId,
        String senderUsername,
        String type,
        String content,
        String fileUrl,
        String createdAt
) {
    public static ModerationTaskPayload from(Message message) {
        return new ModerationTaskPayload(
                message.getId(),
                message.getRoom() != null ? message.getRoom().getId() : null,
                message.getSender() != null ? message.getSender().getId() : null,
                message.getSender() != null ? message.getSender().getUsername() : null,
                message.getType() != null ? message.getType().name() : null,
                message.getContent(),
                message.getFileUrl(),
                message.getCreatedAt() != null ? message.getCreatedAt().toString() : null
        );
    }
}
