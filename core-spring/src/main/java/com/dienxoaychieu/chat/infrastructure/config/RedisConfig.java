package com.dienxoaychieu.chat.infrastructure.config;

import com.dienxoaychieu.chat.infrastructure.realtime.broker.ModerationResultStreamListener;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.PresenceChannelMessageListener;
import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.RedisInboundConsumer;
import java.time.Duration;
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

// Khởi tạo các RedisTemplate, Pub/Sub container và Redis Stream container
@Configuration
@RequiredArgsConstructor
@Slf4j
public class RedisConfig {

    private final AppProperties appProperties;
    private final RedisConnectionFactory redisConnectionFactory;

    public record RedisStreamSubscriptions(
            Subscription inboundSubscription,
            Subscription moderationSubscription
    ) {}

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
    public RedisMessageListenerContainer redisMessageListenerContainer(PresenceChannelMessageListener redisPresenceListener) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(redisConnectionFactory);
        container.setRecoveryInterval(5000L);
        container.setAutoStartup(false);
        container.addMessageListener(
                redisPresenceListener,
                new ChannelTopic(appProperties.getRealtime().getChannels().getPresence())
        );
        return container;
    }

    @Bean(destroyMethod = "stop")
    public StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer() {
        var options = StreamMessageListenerContainer.StreamMessageListenerContainerOptions
                .<String, MapRecord<String, String, String>>builder()
                .pollTimeout(Duration.ofSeconds(1))
                .errorHandler(t -> log.debug("Luồng Redis Stream gián đoạn: {}", t.getMessage()))
                .build();

        return StreamMessageListenerContainer.create(redisConnectionFactory, options);
    }

    @Bean
    public RedisStreamSubscriptions redisStreamSubscriptions(
            StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamContainer,
            RedisInboundConsumer redisInboundConsumer,
            ModerationResultStreamListener redisModerationResultConsumer
    ) {
        Subscription inboundSubscription = streamContainer.receive(
                Consumer.from(appProperties.getRealtime().getChannels().getInboundGroup(), "spring-consumer-1"),
                StreamOffset.create(appProperties.getRealtime().getChannels().getInbound(), ReadOffset.lastConsumed()),
                redisInboundConsumer
        );

        Subscription moderationSubscription = streamContainer.receive(
                Consumer.from(appProperties.getModeration().getStream().getGroup(), "spring-moderation-consumer-1"),
                StreamOffset.create(appProperties.getModeration().getStream().getResults(), ReadOffset.lastConsumed()),
                redisModerationResultConsumer
        );

        return new RedisStreamSubscriptions(inboundSubscription, moderationSubscription);
    }
}
