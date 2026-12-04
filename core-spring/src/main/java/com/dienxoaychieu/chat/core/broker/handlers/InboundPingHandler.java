package com.dienxoaychieu.chat.core.broker.handlers;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.broker.InboundBrokerEvent;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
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
        if (!BrokerConstants.EVENT_PING.equals(brokerEvent.event())) {
            return;
        }
        redisPresenceService.touchPresence(brokerEvent.user().getUsername());
    }
}
