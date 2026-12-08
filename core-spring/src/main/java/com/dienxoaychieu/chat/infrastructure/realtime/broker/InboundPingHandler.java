package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import com.dienxoaychieu.chat.infrastructure.realtime.broker.PresenceHeartbeatPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Cập nhật trạng thái trực tuyến (presence) khi nhận sự kiện PING từ gateway
@Component
@RequiredArgsConstructor
public class InboundPingHandler {

    private final PresenceHeartbeatPort presenceHeartbeatPort;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.PING)) {
            return;
        }
        presenceHeartbeatPort.touchPresence(brokerEvent.username());
    }
}
