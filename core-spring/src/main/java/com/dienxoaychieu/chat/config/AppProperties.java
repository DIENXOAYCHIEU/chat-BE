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

    /** Tự động map từ app.allowed-origins trong application.properties */
    private List<String> allowedOrigins = List.of("http://localhost:5173");

    /** Cấu hình feature flags và kênh Redis giữa Spring Boot và Go Gateway */
    private Realtime realtime = new Realtime();

    @Data
    public static class Realtime {
        private boolean springWsEnabled = true;
        private boolean goBrokerEnabled = false;
        private Channels channels = new Channels();
    }

    @Data
    public static class Channels {
        private String outbound = "chat:outbound";
        private String inbound = "chat:inbound";
        private String inboundGroup = "spring-chat-group";
        private String presence = "chat:presence";
    }

    public boolean isProd() {
        return "prod".equalsIgnoreCase(env);
    }

    public boolean isNgrok() {
        return "ngrok".equalsIgnoreCase(env);
    }

    /** True khi chạy qua HTTPS khác domain (Vercel hoặc ngrok) -> bắt buộc Secure Cookie + SameSite=None */
    public boolean isCrossSiteHttps() {
        return isProd() || isNgrok();
    }

    public boolean isCookieSecure() {
        return isCrossSiteHttps();
    }

    public String getCookieSameSite() {
        return isCrossSiteHttps() ? "None" : "Lax";
    }
}
