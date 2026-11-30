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
