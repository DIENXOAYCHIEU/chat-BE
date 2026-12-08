package com.dienxoaychieu.chat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dienxoaychieu.chat.common.web.ErrorCode;
import com.dienxoaychieu.chat.common.web.GlobalExceptionHandler;
import com.dienxoaychieu.chat.infrastructure.config.OpenApiConfig;
import io.swagger.v3.oas.models.OpenAPI;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.webmvc.api.MultipleOpenApiWebMvcResource;
import org.springdoc.webmvc.core.configuration.MultipleOpenApiSupportConfiguration;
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
    void shouldExportUserAndAdminOpenApiSpecsWithStandardErrorResponses() throws Exception {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI api = config.customOpenAPI();
        config.globalErrorResponsesCustomizer().customise(api);

        assertNotNull(api.getComponents().getSchemas().get("ErrorResponse"));
        assertNotNull(api.getComponents().getSchemas().get("ErrorCode"));
        assertTrue(ErrorCode.values().length >= 10);

        // Quét toàn bộ @RestController và xuất riêng openapi-user.json & openapi-admin.json không cần MySQL/Redis
        try (AnnotationConfigWebApplicationContext ctx = new AnnotationConfigWebApplicationContext()) {
            ctx.setServletContext(new MockServletContext());
            ctx.register(
                    JacksonAutoConfiguration.class,
                    WebMvcAutoConfiguration.class,
                    SpringDocConfiguration.class,
                    SpringDocWebMvcConfiguration.class,
                    MultipleOpenApiSupportConfiguration.class,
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

            MultipleOpenApiWebMvcResource resource = ctx.getBean(MultipleOpenApiWebMvcResource.class);

            String userJson = exportGroup(resource, "user");
            assertTrue(userJson.contains("\"ErrorResponse\""));
            assertTrue(userJson.contains("\"/api/v1/auth/login\""));
            assertFalse(userJson.contains("\"/api/v1/admin/"));

            String adminJson = exportGroup(resource, "admin");
            assertTrue(adminJson.contains("\"ErrorResponse\""));
            assertTrue(adminJson.contains("\"/api/v1/admin/"));
            assertFalse(adminJson.contains("\"/api/v1/auth/login\""));

            Path outDir = Path.of("..", "contracts", "rest").normalize();
            Files.createDirectories(outDir);
            Files.writeString(outDir.resolve("openapi-user.json"), userJson, StandardCharsets.UTF_8);
            Files.writeString(outDir.resolve("openapi-admin.json"), adminJson, StandardCharsets.UTF_8);
        }
    }

    private static String exportGroup(MultipleOpenApiWebMvcResource resource, String group) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/v3/api-docs/" + group);
        req.setServerName("localhost");
        req.setServerPort(8080);
        byte[] bytes = resource.openapiJson(req, "", group, Locale.ENGLISH);
        assertNotNull(bytes);
        String json = new String(bytes, StandardCharsets.UTF_8);
        assertFalse(json.isBlank());
        return json;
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
