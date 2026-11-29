package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.dtos.notification.NotificationUnreadCountResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryNotification {

    Page<NotificationResponse> getMyNotifications(Pageable pageable);

    Page<NotificationResponse> getPendingFriendRequests(Pageable pageable);

    NotificationUnreadCountResponse getUnreadCount();
}
