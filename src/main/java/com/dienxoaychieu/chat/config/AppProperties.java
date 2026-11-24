package com.dienxoaychieu.chat.config;

import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String env = "local";

    public boolean isProd() {
        return "prod".equalsIgnoreCase(env);
    }

    public List<String> getAllowedOrigins() {
        return isProd()
                ? List.of("https://vercel.app")
                : List.of("http://localhost:5173");
    }

    public boolean isCookieSecure() {
        return isProd();
    }

    public String getCookieSameSite() {
        return isProd() ? "None" : "Lax";
    }
}
