package com.dienxoaychieu.chat.controllers.ws;

import com.dienxoaychieu.chat.dtos.message.TypingEventPayload;
import com.dienxoaychieu.chat.dtos.message.TypingRequest;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.services.user.message.helper.MessageRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatTypingController {

    private final MessageRealtimeHelper messageRealtimeHelper;
    private final IQueryUser userQueryService;

    // Client gửi STOMP frame tới: /app/rooms/{roomId}/typing
    @MessageMapping("/rooms/{roomId}/typing")
    public void handleTyping(
            @DestinationVariable Long roomId,
            @Payload TypingRequest request,
            Principal principal
    ) {
        if (principal == null || principal.getName() == null) {
            return;
        }

        User user = userQueryService.findByUsername(principal.getName());
        TypingEventPayload payload = new TypingEventPayload(
                roomId,
                user.getId(),
                user.getName()
        );

        messageRealtimeHelper.sendTypingStatus(roomId, request.typing(), payload);
    }
}
