package com.dienxoaychieu.chat.config;

import com.dienxoaychieu.chat.core.dtos.ErrorCode;
import com.dienxoaychieu.chat.core.dtos.ErrorResponse;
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
import java.util.Arrays;
import java.util.Map;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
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

    // Tự động đính kèm schema ErrorResponse và danh mục mã lỗi chuẩn vào mọi endpoint trong openapi.json
    @Bean
    public OpenApiCustomizer globalErrorResponsesCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            registerSchema(openApi.getComponents(), ErrorCode.class);
            registerSchema(openApi.getComponents(), ErrorResponse.class);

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
