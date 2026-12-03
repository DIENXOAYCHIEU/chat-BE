package com.dienxoaychieu.chat.config;

import com.dienxoaychieu.chat.core.broker.RedisInboundConsumer;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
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
import org.springframework.scheduling.annotation.Scheduled;

// Cấu hình kết nối Redis và các luồng lắng nghe sự kiện realtime từ Go Broker (chống sập khi Redis tắt)
@Configuration
@RequiredArgsConstructor
@Slf4j
public class RedisConfig {

    private final AppProperties appProperties;
    private RedisMessageListenerContainer pubSubContainer;
    private StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamContainer;
    private RedisConnectionFactory redisConnectionFactory;

    // Cấu hình RedisTemplate thao tác dữ liệu dạng chuỗi (String) thuần túy
    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(stringSerializer);
        template.afterPropertiesSet();

        return template;
    }

    // Lắng nghe trạng thái online/offline (Presence) qua Redis Pub/Sub (tắt autoStartup để không làm sập app)
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            RedisPresenceService redisPresenceService
    ) {
        this.redisConnectionFactory = connectionFactory;

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setRecoveryInterval(5000L);
        container.setAutoStartup(false);
        container.addMessageListener(
                redisPresenceService,
                new ChannelTopic(appProperties.getRealtime().getChannels().getPresence())
        );

        this.pubSubContainer = container;
        return container;
    }

    // Lắng nghe luồng tin nhắn đến từ Go Broker qua Redis Streams (bỏ initMethod = "start" để khởi động an toàn)
    @Bean(destroyMethod = "stop")
    public StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            RedisInboundConsumer redisInboundConsumer
    ) {
        this.redisConnectionFactory = connectionFactory;

        String streamKey = appProperties.getRealtime().getChannels().getInbound();
        String group = appProperties.getRealtime().getChannels().getInboundGroup();

        StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions
                        .builder()
                        .pollTimeout(Duration.ofSeconds(1))
                        .errorHandler(t -> log.warn("Lỗi tạm thời trên luồng Redis Stream: {}", t.getMessage()))
                        .build();

        StreamMessageListenerContainer<String, MapRecord<String, String, String>> container =
                StreamMessageListenerContainer.create(connectionFactory, options);

        container.receive(
                Consumer.from(group, "spring-consumer-1"),
                StreamOffset.create(streamKey, ReadOffset.lastConsumed()),
                redisInboundConsumer
        );

        this.streamContainer = container;
        return container;
    }

    // Tự động kích hoạt kết nối Redis sau khi Spring Boot đã khởi động xong (và thử lại mỗi 10s nếu Redis chưa bật)
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(fixedDelay = 10000L, initialDelay = 10000L)
    public void tryStartRedisListeners() {
        if (redisConnectionFactory == null) {
            return;
        }

        boolean pubSubRunning = pubSubContainer != null && pubSubContainer.isRunning();
        boolean streamRunning = streamContainer != null && streamContainer.isRunning();
        if (pubSubRunning && streamRunning) {
            return;
        }

        try (var connection = redisConnectionFactory.getConnection()) {
            connection.ping(); // Kiểm tra Redis đã sống chưa trước khi start container

            String streamKey = appProperties.getRealtime().getChannels().getInbound();
            String group = appProperties.getRealtime().getChannels().getInboundGroup();
            ensureConsumerGroup(redisConnectionFactory, streamKey, group);

            if (pubSubContainer != null && !pubSubContainer.isRunning()) {
                pubSubContainer.start();
                log.info("Đã kết nối Redis Pub/Sub Listener (Presence).");
            }

            if (streamContainer != null && !streamContainer.isRunning()) {
                streamContainer.start();
                log.info("Đã kết nối Redis Stream Listener (Inbound Broker).");
            }
        } catch (Exception ex) {
            log.warn("Redis/Go Broker chưa sẵn sàng ({}). Core-Spring vẫn chạy bình thường ở chế độ REST API.", ex.getMessage());
        }
    }

    // Khởi tạo Stream và Consumer Group nếu chưa tồn tại trên Redis
    private void ensureConsumerGroup(RedisConnectionFactory connectionFactory, String streamKey, String group) {
        try (var connection = connectionFactory.getConnection()) {
            connection.streamCommands().xGroupCreate(
                    streamKey.getBytes(StandardCharsets.UTF_8),
                    group,
                    ReadOffset.from("0-0"),
                    true
            );
            log.info("Đã khởi tạo Redis Stream '{}' với consumer group '{}'", streamKey, group);
        } catch (Exception ex) {
            log.debug("Consumer group '{}' trên stream '{}' đã tồn tại: {}", group, streamKey, ex.getMessage());
        }
    }
}
