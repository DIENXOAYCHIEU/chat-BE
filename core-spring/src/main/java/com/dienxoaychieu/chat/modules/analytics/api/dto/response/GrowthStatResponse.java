package com.dienxoaychieu.chat.modules.analytics.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record GrowthStatResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) LocalDate date,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long newUsers,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long newMessages,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long newRooms
) {}
