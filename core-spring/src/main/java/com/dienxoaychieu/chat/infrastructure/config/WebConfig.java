package com.dienxoaychieu.chat.infrastructure.config;

import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import java.nio.file.Paths;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Paths.get(appProperties.getStorage().getLocalDir())
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        String baseUrl = appProperties.getStorage().getPublicBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "/uploads";
        }
        String pattern = baseUrl.endsWith("/") ? baseUrl + "**" : baseUrl + "/**";

        registry.addResourceHandler(pattern)
                .addResourceLocations(uploadPath);
    }
}
