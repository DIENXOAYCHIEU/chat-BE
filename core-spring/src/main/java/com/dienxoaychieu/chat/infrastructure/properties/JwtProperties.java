package com.dienxoaychieu.chat.infrastructure.properties;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret;
    private Duration expiration;
    private Duration refreshExpiration;
}
