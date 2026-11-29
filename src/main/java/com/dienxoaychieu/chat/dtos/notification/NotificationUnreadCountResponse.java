package com.dienxoaychieu.chat.dtos.notification;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationUnreadCountResponse {

    private long unreadCount;
}
