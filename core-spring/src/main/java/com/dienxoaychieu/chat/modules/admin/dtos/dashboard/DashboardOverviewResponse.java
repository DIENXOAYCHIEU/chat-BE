package com.dienxoaychieu.chat.modules.admin.dtos.dashboard;

import lombok.Builder;

@Builder
public record DashboardOverviewResponse(
        long totalUsers,
        long activeUsersToday,
        long onlineUsersNow,
        long lockedUsers,
        long totalRooms,
        long totalGroupRooms,
        long totalMessages,
        long messagesToday,
        long pendingModerationAlerts
) {}
