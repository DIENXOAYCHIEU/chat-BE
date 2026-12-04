package com.dienxoaychieu.chat.config;

import com.dienxoaychieu.chat.core.broker.RedisInboundConsumer;
import com.dienxoaychieu.chat.core.broker.RedisModerationResultConsumer;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class RedisConfig {

    private final AppProperties appProperties;
    private final RedisConnectionFactory redisConnectionFactory;

    private RedisMessageListenerContainer pubSubContainer;
    private StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamContainer;
    private Subscription inboundSubscription;
    private Subscription moderationSubscription;

    // Cờ theo dõi trạng thái để tránh spam log khi Redis tắt lâu
    private final AtomicBoolean isRedisDownLogged = new AtomicBoolean(false);

    @Bean
    public RedisTemplate<String, String> redisTemplate() {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(stringSerializer);
        template.afterPropertiesSet();
        return template;
    }

    @Bean(destroyMethod = "stop")
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisPresenceService redisPresenceService) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(redisConnectionFactory);
        container.setRecoveryInterval(5000L);
        container.setAutoStartup(false);
        container.addMessageListener(
            redisPresenceService,
            new ChannelTopic(appProperties.getRealtime().getChannels().getPresence())
        );
        this.pubSubContainer = container;
        return container;
    }

    @Bean(destroyMethod = "stop")
    public StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer(
        RedisInboundConsumer redisInboundConsumer,
        RedisModerationResultConsumer redisModerationResultConsumer
    ) {
        var options = StreamMessageListenerContainer.StreamMessageListenerContainerOptions
            .<String, MapRecord<String, String, String>>builder()
            .pollTimeout(Duration.ofSeconds(1))
            .errorHandler(t -> log.debug("Luồng Redis Stream gián đoạn: {}", t.getMessage()))
            .build();

        StreamMessageListenerContainer<String, MapRecord<String, String, String>> container =
            StreamMessageListenerContainer.create(redisConnectionFactory, options);

        // Đăng ký sẵn các Subscription nhưng chưa start container
        this.inboundSubscription = container.receive(
            Consumer.from(appProperties.getRealtime().getChannels().getInboundGroup(), "spring-consumer-1"),
            StreamOffset.create(appProperties.getRealtime().getChannels().getInbound(), ReadOffset.lastConsumed()),
            redisInboundConsumer
        );

        this.moderationSubscription = container.receive(
            Consumer.from(appProperties.getModeration().getStream().getGroup(), "spring-moderation-consumer-1"),
            StreamOffset.create(appProperties.getModeration().getStream().getResults(), ReadOffset.lastConsumed()),
            redisModerationResultConsumer
        );

        this.streamContainer = container;
        return container;
    }

    /**
     * Chỉ dùng 1 cơ chế @Scheduled duy nhất (initialDelay = 1s, lặp lại mỗi 10s).
     * Xử lý cả lúc khởi động lẫn lúc Redis sập giữa chừng rồi bật lại.
     */
    @Scheduled(fixedDelay = 10000L, initialDelay = 1000L)
    public synchronized void monitorAndStartRedisListeners() {
        boolean isPubSubAlive = pubSubContainer != null && pubSubContainer.isRunning();
        boolean isStreamAlive = streamContainer != null && streamContainer.isRunning()
            && inboundSubscription != null && inboundSubscription.isActive()
            && moderationSubscription != null && moderationSubscription.isActive();

        // Nếu cả 2 luồng đều đang hoạt động bình thường thì thoát sớm
        if (isPubSubAlive && isStreamAlive) {
            return;
        }

        try (var connection = redisConnectionFactory.getConnection()) {
            // 1. Kiểm tra kết nối thực tế bằng lệnh PING
            connection.ping();

            // 2. Đảm bảo Stream & Consumer Group tồn tại (phòng trường hợp Redis vừa restart mất dữ liệu RAM)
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

            // 3. Khởi động Pub/Sub nếu chưa chạy
            if (pubSubContainer != null && !pubSubContainer.isRunning()) {
                pubSubContainer.start();
                log.info("Đã kết nối Redis Pub/Sub Listener (Presence).");
            }

            // 4. Khởi động hoặc khởi động lại Stream Container nếu bị dừng
            if (streamContainer != null) {
                if (!streamContainer.isRunning()) {
                    streamContainer.start();
                }
                log.info("Đã kết nối Redis Stream Listener (Inbound & Moderation).");
            }

            // Reset cờ báo lỗi sau khi kết nối thành công
            isRedisDownLogged.set(false);

        } catch (Exception ex) {
            // Chỉ log WARN ở lần đầu tiên phát hiện mất kết nối
            if (isRedisDownLogged.compareAndSet(false, true)) {
                log.warn("Redis/Go Broker chưa sẵn sàng ({}). Core-Spring vẫn chạy bình thường ở chế độ REST API và sẽ tự động thử lại ngầm.", ex.getMessage());
            } else {
                log.debug("Đang thử kết nối lại Redis...: {}", ex.getMessage());
            }
        }
    }

    private void ensureConsumerGroup(org.springframework.data.redis.connection.RedisConnection connection, String streamKey, String group) {
        try {
            connection.streamCommands().xGroupCreate(
                streamKey.getBytes(StandardCharsets.UTF_8),
                group,
                ReadOffset.from("0-0"),
                true // mkstream = true: tự tạo stream nếu chưa có
            );
            log.info("Đã khởi tạo Redis Stream '{}' với consumer group '{}'", streamKey, group);
        } catch (Exception ex) {
            // Bỏ qua lỗi BUSYGROUP (Consumer Group đã tồn tại)
            if (ex.getMessage() == null || !ex.getMessage().contains("BUSYGROUP")) {
                log.debug("Không thể tạo consumer group '{}' trên '{}': {}", group, streamKey, ex.getMessage());
            }
        }
    }
}
