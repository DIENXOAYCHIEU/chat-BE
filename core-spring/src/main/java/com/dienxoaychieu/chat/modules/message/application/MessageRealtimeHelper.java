package com.dienxoaychieu.chat.modules.message.application;

import com.dienxoaychieu.chat.modules.message.api.dto.MessageResponse;
import com.dienxoaychieu.chat.modules.message.api.dto.TypingEventPayload;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import org.springframework.stereotype.Component;

// Phát các sự kiện realtime liên quan tới tin nhắn trong phòng chat
@Component
public class MessageRealtimeHelper extends BaseMessageRealtimeService<MessageResponse, TypingEventPayload> {

    public MessageRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }
}
