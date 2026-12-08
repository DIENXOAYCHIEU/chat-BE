package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.api.dto.response.TypingEventPayload;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import org.springframework.stereotype.Component;
import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageRealtimeService;

// Phát các sự kiện realtime liên quan tới tin nhắn trong phòng chat
@Component
public class MessageRealtimeHelper extends BaseMessageRealtimeService<MessageResponse, TypingEventPayload> {

    public MessageRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }
}
