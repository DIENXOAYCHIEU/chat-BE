package com.dienxoaychieu.chat.infrastructure.config;

import com.dienxoaychieu.chat.common.web.ErrorCode;
import com.dienxoaychieu.chat.common.web.ErrorResponse;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.PropertyCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Chat Application API")
                        .version("1.0")
                        .description("Tài liệu REST API cho hệ thống Chat (kèm ErrorResponse & ErrorCode chuẩn hóa)"))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                            new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                        ));
    }


    @Bean
    public GroupedOpenApi userApiGroup() {
        return GroupedOpenApi.builder()
                .group("user")
                .displayName("User API")
                .pathsToMatch("/api/v1/**")
                .pathsToExclude("/api/v1/admin/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApiGroup() {
        return GroupedOpenApi.builder()
                .group("admin")
                .displayName("Admin API")
                .pathsToMatch("/api/v1/admin/**")
                .build();
    }

    // Chuyển @Schema(nullable = true) sang chuẩn OpenAPI 3.1 (type: [..., "null"] / oneOf) để openapi-typescript sinh đúng `| null`
    @Bean
    public PropertyCustomizer openApi31NullablePropertyCustomizer() {
        return (Schema property, AnnotatedType type) -> {
            if (property == null || type == null || !hasNullableAnnotation(type.getCtxAnnotations())) {
                return property;
            }
            return makeNullableSchema(property);
        };
    }

    // Tự động đính kèm schema ErrorResponse, ErrorCode và chuẩn hóa nullable OpenAPI 3.1 từ @Schema(nullable = true)
    @Bean
    public OpenApiCustomizer globalErrorResponsesCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            registerSchema(openApi.getComponents(), ErrorCode.class);
            registerSchema(openApi.getComponents(), ErrorResponse.class);
            applyDtoNullableSchemas(openApi.getComponents());

            if (openApi.getPaths() == null) {
                return;
            }
            Schema<?> errorRef = new Schema<>().$ref("#/components/schemas/ErrorResponse");
            openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(operation -> {
                    ApiResponses responses = operation.getResponses();
                    if (responses == null) {
                        responses = new ApiResponses();
                        operation.setResponses(responses);
                    }
                    addErrorResponseIfAbsent(responses, "400", "Bad Request (BAD_REQUEST / VALIDATION_FAILED / TYPE_MISMATCH / FILE_TOO_LARGE)", errorRef);
                    addErrorResponseIfAbsent(responses, "401", "Unauthorized (UNAUTHORIZED / INVALID_CREDENTIALS)", errorRef);
                    addErrorResponseIfAbsent(responses, "403", "Forbidden (FORBIDDEN / ACCESS_DENIED)", errorRef);
                    addErrorResponseIfAbsent(responses, "404", "Not Found (RESOURCE_NOT_FOUND)", errorRef);
                    addErrorResponseIfAbsent(responses, "409", "Conflict (DUPLICATE_RESOURCE)", errorRef);
                    addErrorResponseIfAbsent(responses, "500", "Internal Server Error (INTERNAL_SERVER_ERROR)", errorRef);
                })
            );
        };
    }

    @SuppressWarnings("rawtypes")
    private void applyDtoNullableSchemas(Components components) {
        if (components.getSchemas() == null) {
            return;
        }
        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter((metadataReader, metadataReaderFactory) -> true);

        for (BeanDefinition bd : scanner.findCandidateComponents("com.dienxoaychieu.chat")) {
            String className = bd.getBeanClassName();
            if (className == null) {
                continue;
            }
            try {
                Class<?> clazz = Class.forName(className);
                applyNullableFieldsForClass(components, clazz);
                for (Class<?> nested : clazz.getDeclaredClasses()) {
                    applyNullableFieldsForClass(components, nested);
                }
            } catch (Throwable ignored) {
                // Bỏ qua các class không nạp được ở ngữ cảnh test
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void applyNullableFieldsForClass(Components components, Class<?> clazz) {
        Schema<?> schema = components.getSchemas().get(clazz.getSimpleName());
        if (schema == null || schema.getProperties() == null) {
            return;
        }
        for (Field field : clazz.getDeclaredFields()) {
            io.swagger.v3.oas.annotations.media.Schema ann =
                    field.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class);
            if (ann == null) {
                continue;
            }
            String propName = resolveJsonPropertyName(field);
            Schema<?> propSchema = schema.getProperties().get(propName);
            if (propSchema == null) {
                continue;
            }
            if (ann.requiredMode() == io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED
                    && (schema.getRequired() == null || !schema.getRequired().contains(propName))) {
                schema.addRequiredItem(propName);
            }
            if (ann.nullable()) {
                schema.getProperties().put(propName, makeNullableSchema(propSchema));
            }
        }
    }

    private String resolveJsonPropertyName(Field field) {
        String name = field.getName();
        // Jackson chuyển boolean isXxx -> xxx khi serialize JSON
        if ((field.getType() == boolean.class) && name.startsWith("is") && name.length() > 2 && Character.isUpperCase(name.charAt(2))) {
            return Character.toLowerCase(name.charAt(2)) + name.substring(3);
        }
        return name;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Schema makeNullableSchema(Schema property) {
        if (property.getOneOf() != null && property.getOneOf().stream().anyMatch(s -> {
            Schema<?> item = (Schema<?>) s;
            return item.getTypes() != null && item.getTypes().contains("null");
        })) {
            return property;
        }
        if (property.get$ref() != null) {
            String ref = property.get$ref();
            Schema<?> nullableRef = new Schema<>();
            nullableRef.setOneOf(List.of(
                    new Schema<>().$ref(ref),
                    new Schema<>().types(Set.of("null"))
            ));
            return nullableRef;
        }
        if (property.getEnum() != null && !property.getEnum().isEmpty()) {
            Schema<?> enumBranch = new Schema<>();
            Set<String> baseTypes = extractTypes(property);
            enumBranch.setTypes(baseTypes.isEmpty() ? Set.of("string") : baseTypes);
            enumBranch.setEnum(property.getEnum());
            Schema<?> nullableEnum = new Schema<>();
            nullableEnum.setOneOf(List.of(
                    enumBranch,
                    new Schema<>().types(Set.of("null"))
            ));
            return nullableEnum;
        }
        Set<String> nextTypes = extractTypes(property);
        if (!nextTypes.isEmpty()) {
            nextTypes.add("null");
            property.setType(null);
            property.setTypes(nextTypes);
        }
        return property;
    }

    @SuppressWarnings("rawtypes")
    private Set<String> extractTypes(Schema property) {
        Set<String> types = new LinkedHashSet<>();
        if (property.getTypes() != null) {
            types.addAll(property.getTypes());
        }
        if (property.getType() != null && !property.getType().isBlank()) {
            types.add(property.getType());
        }
        return types;
    }

    private boolean hasNullableAnnotation(Annotation[] annotations) {
        if (annotations == null) {
            return false;
        }
        for (Annotation ann : annotations) {
            if (ann instanceof io.swagger.v3.oas.annotations.media.Schema s && s.nullable()) {
                return true;
            }
        }
        return false;
    }

    private void registerSchema(Components components, Class<?> type) {
        Map<String, Schema> resolved = ModelConverters.getInstance().readAll(type);
        if (resolved != null && !resolved.isEmpty()) {
            resolved.forEach((name, schema) -> {
                if (components.getSchemas() == null || !components.getSchemas().containsKey(name)) {
                    components.addSchemas(name, schema);
                }
            });
            return;
        }
        if (type.isEnum()) {
            StringSchema enumSchema = new StringSchema();
            enumSchema.setDescription("Enum " + type.getSimpleName());
            Arrays.stream(type.getEnumConstants())
                    .map(Object::toString)
                    .forEach(enumSchema::addEnumItemObject);
            if (components.getSchemas() == null || !components.getSchemas().containsKey(type.getSimpleName())) {
                components.addSchemas(type.getSimpleName(), enumSchema);
            }
        }
    }

    private void addErrorResponseIfAbsent(ApiResponses responses, String status, String description, Schema<?> refSchema) {
        if (responses.containsKey(status)) {
            return;
        }
        Content content = new Content().addMediaType("application/json", new MediaType().schema(refSchema));
        responses.addApiResponse(status, new ApiResponse().description(description).content(content));
    }
}
