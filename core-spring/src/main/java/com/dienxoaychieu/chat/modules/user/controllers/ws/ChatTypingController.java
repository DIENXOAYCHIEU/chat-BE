package com.dienxoaychieu.chat.modules.user.controllers.ws;

import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingRequest;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.services.message.helper.MessageRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@ConditionalOnProperty(
        prefix = "app.realtime",
        name = "spring-ws-enabled",
        havingValue = "true",
        matchIfMissing = true
)
@RequiredArgsConstructor
public class ChatTypingController {

    private final MessageRealtimeHelper messageRealtimeHelper;
    private final IBaseUserService userQueryService;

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
