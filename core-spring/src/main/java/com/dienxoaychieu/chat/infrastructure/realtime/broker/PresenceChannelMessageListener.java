package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import org.springframework.data.redis.connection.MessageListener;

// Marker interface cho Redis Pub/Sub listener kênh presence để shared/config không import module user
public interface PresenceChannelMessageListener extends MessageListener {
}
