package com.dienxoaychieu.chat.modules.notification.api.dto.response;

import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminNotificationResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long senderId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String senderName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String senderAvatar;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationTargetEnum targetType;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationTypeEnum type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationStatusEnum status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Boolean isRead;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime readAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;
}
