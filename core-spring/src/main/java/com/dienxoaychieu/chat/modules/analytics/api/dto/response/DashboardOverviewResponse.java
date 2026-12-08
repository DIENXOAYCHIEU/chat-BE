package com.dienxoaychieu.chat.modules.analytics.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record DashboardOverviewResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalUsers,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long activeUsersToday,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long onlineUsersNow,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long lockedUsers,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalRooms,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalGroupRooms,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalMessages,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long messagesToday,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long pendingModerationAlerts
) {}
