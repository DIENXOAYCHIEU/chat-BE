package com.dienxoaychieu.chat.infrastructure.properties;

import java.time.Duration;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String env = "local";

    /** Tự động map từ app.allowed-origins trong application.properties */
    private List<String> allowedOrigins = List.of("http://localhost:5173");

    /** Cấu hình kênh Redis giữa Spring Boot và Go Realtime Gateway */
    private Realtime realtime = new Realtime();

    /** Cấu hình kiểm duyệt tự động (từ khóa cấm, cảnh cáo, Redis Stream AI) */
    private Moderation moderation = new Moderation();

    /** Cấu hình lưu trữ tệp (local hoặc object storage như S3/MinIO) */
    private Storage storage = new Storage();

    @Data
    public static class Realtime {
        private Channels channels = new Channels();
        private Duration roomMembersCacheTtl = Duration.ofHours(6);
    }

    @Data
    public static class Channels {
        private String outbound = "chat:outbound";
        private String inbound = "chat:inbound";
        private String inboundGroup = "spring-chat-group";
        private String presence = "chat:presence";
    }

    @Data
    public static class Moderation {
        private Stream stream = new Stream();
        private int autoLockWarningThreshold = 3;
        private int autoLockDays = 7;
        private double aiFlagThreshold = 0.7;

        @Data
        public static class Stream {
            private String tasks = "moderation:tasks";
            private String results = "moderation:results";
            private String group = "spring-moderation-group";
        }
    }

    @Data
    public static class Storage {
        private String type = "local";
        private String localDir = System.getProperty("user.home") + "/chat-uploads";
        private String publicBaseUrl = "/uploads";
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
