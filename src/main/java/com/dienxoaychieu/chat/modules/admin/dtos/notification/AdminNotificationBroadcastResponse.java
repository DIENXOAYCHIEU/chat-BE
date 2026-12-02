package com.dienxoaychieu.chat.modules.admin.dtos.notification;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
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
    private Long broadcastId;
    private String title;
    private String content;
    private NotificationTargetEnum targetScope;
    private long totalRecipients;
    private long readCount;
    private String createdByUsername;
    private LocalDateTime createdAt;
}