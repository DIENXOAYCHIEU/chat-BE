package com.dienxoaychieu.chat.modules.user.helpers.message;

import com.dienxoaychieu.chat.core.services.realtime.BaseRealtimeService;
import com.dienxoaychieu.chat.core.services.message.BaseMessageRealtimeService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import org.springframework.stereotype.Component;

// Phát các sự kiện realtime liên quan tới tin nhắn trong phòng chat
@Component
public class MessageRealtimeHelper extends BaseMessageRealtimeService<MessageResponse, TypingEventPayload> {

    public MessageRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }
}
