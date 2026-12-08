package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.stream.StreamListener;

// Marker interface cho Redis Stream consumer kết quả kiểm duyệt AI để shared/config không import module moderation
public interface ModerationResultStreamListener extends StreamListener<String, MapRecord<String, String, String>> {
}
