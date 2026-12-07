package com.dienxoaychieu.chat.modules.user.dtos.room.pin;

// Payload sự kiện realtime khi bỏ ghim tin nhắn trong phòng chat
public record MessageUnpinnedPayload(
        Long roomId,
        Long messageId
) {}
