package com.dienxoaychieu.chat.modules.notification.api.dto.response;

import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminNotificationBroadcastResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long broadcastId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationTargetEnum targetScope;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long totalRecipients;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long readCount;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String createdByUsername;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
