package com.dienxoaychieu.chat.modules.user.services.message.helper;

import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.services.BaseMessageRealtimeService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import org.springframework.stereotype.Component;

@Component
public class MessageRealtimeHelper extends BaseMessageRealtimeService<MessageResponse, TypingEventPayload> {

    public MessageRealtimeHelper(IBaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }
}
