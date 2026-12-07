package com.dienxoaychieu.chat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dienxoaychieu.chat.shared.config.OpenApiConfig;
import com.dienxoaychieu.chat.shared.web.ErrorCode;
import com.dienxoaychieu.chat.shared.web.GlobalExceptionHandler;
import io.swagger.v3.oas.models.OpenAPI;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.webmvc.api.OpenApiWebMvcResource;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

class OpenApiContractExportTest {

    @Test
    void shouldExportOpenApiSpecWithStandardErrorResponses() throws Exception {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI api = config.customOpenAPI();
        config.globalErrorResponsesCustomizer().customise(api);

        assertNotNull(api.getComponents().getSchemas().get("ErrorResponse"));
        assertNotNull(api.getComponents().getSchemas().get("ErrorCode"));
        assertTrue(ErrorCode.values().length >= 10);

        // Quét toàn bộ @RestController và xuất openapi.json không cần kết nối MySQL/Redis
        try (AnnotationConfigWebApplicationContext ctx = new AnnotationConfigWebApplicationContext()) {
            ctx.setServletContext(new MockServletContext());
            ctx.register(
                    JacksonAutoConfiguration.class,
                    WebMvcAutoConfiguration.class,
                    SpringDocConfiguration.class,
                    SpringDocWebMvcConfiguration.class,
                    SpringDocConfigProperties.class,
                    SwaggerUiConfigProperties.class,
                    OpenApiConfig.class,
                    GlobalExceptionHandler.class
            );

            ClassPathScanningCandidateComponentProvider scanner =
                    new ClassPathScanningCandidateComponentProvider(false);
            scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

            ctx.addBeanFactoryPostProcessor(beanFactory -> {
                for (BeanDefinition bd : scanner.findCandidateComponents("com.dienxoaychieu.chat")) {
                    try {
                        Class<?> controllerClass = Class.forName(bd.getBeanClassName());
                        beanFactory.registerSingleton(
                                controllerClass.getSimpleName(),
                                instantiateWithMocks(controllerClass)
                        );
                    } catch (ClassNotFoundException ex) {
                        throw new IllegalStateException(ex);
                    }
                }
            });

            ctx.refresh();

            OpenApiWebMvcResource resource = ctx.getBean(OpenApiWebMvcResource.class);
            MockHttpServletRequest req = new MockHttpServletRequest("GET", "/v3/api-docs");
            req.setServerName("localhost");
            req.setServerPort(8080);

            byte[] openApiBytes = resource.openapiJson(req, "", java.util.Locale.ENGLISH);
            assertNotNull(openApiBytes);
            String json = new String(openApiBytes, StandardCharsets.UTF_8);
            assertFalse(json.isBlank());
            assertTrue(json.contains("\"ErrorResponse\""));
            assertTrue(json.contains("\"/api/v1/auth/login\""));

            Path outPath = Path.of("..", "contracts", "rest", "openapi.json").normalize();
            Files.createDirectories(outPath.getParent());
            Files.writeString(outPath, json, StandardCharsets.UTF_8);
        }
    }

    private static Object instantiateWithMocks(Class<?> clazz) {
        try {
            Constructor<?>[] ctors = clazz.getDeclaredConstructors();
            Constructor<?> target = ctors[0];
            for (Constructor<?> ctor : ctors) {
                if (ctor.getParameterCount() > target.getParameterCount()) {
                    target = ctor;
                }
            }
            target.setAccessible(true);
            Object[] args = Arrays.stream(target.getParameterTypes())
                    .map(OpenApiContractExportTest::mockOrDefault)
                    .toArray();
            return target.newInstance(args);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot instantiate controller " + clazz.getName(), ex);
        }
    }

    private static Object mockOrDefault(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) return false;
            if (type == int.class) return 0;
            if (type == long.class) return 0L;
        }
        return Mockito.mock(type);
    }
}
