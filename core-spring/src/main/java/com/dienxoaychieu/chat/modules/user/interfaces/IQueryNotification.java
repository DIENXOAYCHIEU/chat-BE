package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryNotification {

    Page<NotificationResponse> getMyNotifications(Pageable pageable);

    Page<NotificationResponse> getMyNotificationsByType(NotificationTypeEnum type, Pageable pageable);

    List<Long> getSentPendingFriendRequestIds();

    NotificationUnreadCountResponse getUnreadCount();

    NotificationRecipient getPendingFriendRequest(Long senderId, Long recipientId);
}
