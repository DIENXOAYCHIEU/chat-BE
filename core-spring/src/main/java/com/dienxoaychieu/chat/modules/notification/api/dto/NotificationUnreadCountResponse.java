package com.dienxoaychieu.chat.modules.notification.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationUnreadCountResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long unreadCount;
}
