package com.dienxoaychieu.chat.modules.user.dtos.notification;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationUnreadCountResponse {

    private long unreadCount;
}
