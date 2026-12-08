package com.dienxoaychieu.chat.modules.notification.api.dto.response;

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
