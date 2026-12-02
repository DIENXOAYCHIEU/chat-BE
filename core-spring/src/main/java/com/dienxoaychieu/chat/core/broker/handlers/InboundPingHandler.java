package com.dienxoaychieu.chat.core.broker.handlers;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IInboundEventHandler;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class InboundPingHandler implements IInboundEventHandler {

    private final RedisPresenceService redisPresenceService;

    @Override
    public Set<String> supportedEvents() {
        return Set.of(BrokerConstants.EVENT_PING);
    }

    @Override
    public void handle(User user, Long roomId, String event, JsonNode data) {
        redisPresenceService.touchPresence(user.getUsername());
    }
}
