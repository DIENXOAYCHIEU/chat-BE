package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.dtos.notification.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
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
