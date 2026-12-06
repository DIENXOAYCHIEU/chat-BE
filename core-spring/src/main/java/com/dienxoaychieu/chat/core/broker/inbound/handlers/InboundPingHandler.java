package com.dienxoaychieu.chat.core.broker.inbound.handlers;

import com.dienxoaychieu.chat.core.broker.inbound.InboundBrokerEvent;
import com.dienxoaychieu.chat.core.broker.inbound.InboundEventType;
import com.dienxoaychieu.chat.core.broker.presence.RedisPresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Cập nhật trạng thái trực tuyến (presence) khi nhận sự kiện PING từ gateway
@Component
@RequiredArgsConstructor
public class InboundPingHandler {

    private final RedisPresenceService redisPresenceService;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.PING)) {
            return;
        }
        redisPresenceService.touchPresence(brokerEvent.user().getUsername());
    }
}
