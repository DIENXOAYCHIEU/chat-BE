package com.dienxoaychieu.chat.modules.user.dtos.notification;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private Long id;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private NotificationTargetEnum targetType;
    private NotificationTypeEnum type;
    private NotificationStatusEnum status;
    private String title;
    private String content;
    private Long roomId;
    private Boolean isRead;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
