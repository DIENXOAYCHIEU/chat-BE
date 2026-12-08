package com.dienxoaychieu.chat.modules.analytics.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record StorageStatResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalFiles,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalSizeBytes,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long imageCount,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long imageSizeBytes,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long videoCount,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long videoSizeBytes,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long audioCount,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long audioSizeBytes,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long documentCount,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long documentSizeBytes
) {}
