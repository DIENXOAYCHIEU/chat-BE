package com.dienxoaychieu.chat.shared.realtime.transport;

// Cổng giao vận tầng dưới chịu trách nhiệm đẩy RealtimePushEvent ra message broker
public interface RealtimeOutboundTransport {

    void publish(RealtimePushEvent event);
}
