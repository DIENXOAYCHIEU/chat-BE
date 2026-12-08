package com.dienxoaychieu.chat.infrastructure.config;

import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import com.dienxoaychieu.chat.infrastructure.config.RedisConfig.RedisStreamSubscriptions;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Giám sát kết nối Redis, tự động tạo Consumer Group và khôi phục Pub/Sub + Stream Listener
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisListenerLifecycle {

    private final AppProperties appProperties;
    private final RedisConnectionFactory redisConnectionFactory;
    private final RedisMessageListenerContainer pubSubContainer;
    private final StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamContainer;
    private final RedisStreamSubscriptions streamSubscriptions;

    // Cờ theo dõi trạng thái để tránh spam log khi Redis tắt lâu
    private final AtomicBoolean isRedisDownLogged = new AtomicBoolean(false);

    /**
     * Chỉ dùng 1 cơ chế @Scheduled duy nhất (initialDelay = 1s, lặp lại mỗi 10s).
     * Xử lý cả lúc khởi động lẫn lúc Redis sập giữa chừng rồi bật lại.
     */
    @Scheduled(fixedDelay = 10000L, initialDelay = 1000L)
    public synchronized void monitorAndStartRedisListeners() {
        boolean isPubSubAlive = pubSubContainer.isRunning();
        boolean isStreamAlive = streamContainer.isRunning()
                && streamSubscriptions.inboundSubscription().isActive()
                && streamSubscriptions.moderationSubscription().isActive();

        if (isPubSubAlive && isStreamAlive) {
            return;
        }

        try (var connection = redisConnectionFactory.getConnection()) {
            connection.ping();

            ensureConsumerGroup(
                    connection,
                    appProperties.getRealtime().getChannels().getInbound(),
                    appProperties.getRealtime().getChannels().getInboundGroup()
            );
            ensureConsumerGroup(
                    connection,
                    appProperties.getModeration().getStream().getResults(),
                    appProperties.getModeration().getStream().getGroup()
            );

            if (!pubSubContainer.isRunning()) {
                pubSubContainer.start();
                log.info("Đã kết nối Redis Pub/Sub Listener (Presence).");
            }

            if (!streamContainer.isRunning()) {
                streamContainer.start();
                log.info("Đã kết nối Redis Stream Listener (Inbound & Moderation).");
            }

            isRedisDownLogged.set(false);
        } catch (Exception ex) {
            if (isRedisDownLogged.compareAndSet(false, true)) {
                log.warn("Redis/Go Broker chưa sẵn sàng ({}). Core-Spring vẫn chạy bình thường ở chế độ REST API và sẽ tự động thử lại ngầm.", ex.getMessage());
            } else {
                log.debug("Đang thử kết nối lại Redis...: {}", ex.getMessage());
            }
        }
    }

    private void ensureConsumerGroup(RedisConnection connection, String streamKey, String group) {
        try {
            connection.streamCommands().xGroupCreate(
                    streamKey.getBytes(StandardCharsets.UTF_8),
                    group,
                    ReadOffset.from("0-0"),
                    true
            );
            log.info("Đã khởi tạo Redis Stream '{}' với consumer group '{}'", streamKey, group);
        } catch (Exception ex) {
            if (ex.getMessage() == null || !ex.getMessage().contains("BUSYGROUP")) {
                log.debug("Không thể tạo consumer group '{}' trên '{}': {}", group, streamKey, ex.getMessage());
            }
        }
    }
}
