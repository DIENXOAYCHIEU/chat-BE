package com.dienxoaychieu.chat.modules.moderation.application.port;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;

// Cổng đẩy tin nhắn sang hệ thống kiểm duyệt AI bất đồng bộ (SOLID DIP)
public interface AiModerationPort {
    void enqueueForAiModeration(Message message);
}
