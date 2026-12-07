package com.dienxoaychieu.chat.modules.room.api.dto.response;

// Payload sự kiện realtime khi bỏ ghim tin nhắn trong phòng chat
public record MessageUnpinnedPayload(
        Long roomId,
        Long messageId
) {}
