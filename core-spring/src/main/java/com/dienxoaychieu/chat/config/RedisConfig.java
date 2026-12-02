package com.dienxoaychieu.chat.config;

import com.dienxoaychieu.chat.core.broker.RedisInboundConsumer;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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

@Configuration
@RequiredArgsConstructor
@Slf4j
public class RedisConfig {

    private final AppProperties appProperties;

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

    @Bean
    @ConditionalOnProperty(prefix = "app.realtime", name = "go-broker-enabled", havingValue = "true")
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            RedisPresenceService redisPresenceService
    ) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(
                redisPresenceService,
                new ChannelTopic(appProperties.getRealtime().getChannels().getPresence())
        );
        return container;
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    @ConditionalOnProperty(prefix = "app.realtime", name = "go-broker-enabled", havingValue = "true")
    public StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            RedisInboundConsumer redisInboundConsumer
    ) {
        String streamKey = appProperties.getRealtime().getChannels().getInbound();
        String group = appProperties.getRealtime().getChannels().getInboundGroup();

        ensureConsumerGroup(connectionFactory, streamKey, group);

        StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions
                        .builder()
                        .pollTimeout(Duration.ofSeconds(1))
                        .build();

        StreamMessageListenerContainer<String, MapRecord<String, String, String>> container =
                StreamMessageListenerContainer.create(connectionFactory, options);

        container.receive(
                Consumer.from(group, "spring-consumer-1"),
                StreamOffset.create(streamKey, ReadOffset.lastConsumed()),
                redisInboundConsumer
        );
        return container;
    }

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
            log.debug("Consumer group '{}' trên stream '{}' đã tồn tại hoặc chưa thể tạo ngay: {}",
                    group, streamKey, ex.getMessage());
        }
    }
}
