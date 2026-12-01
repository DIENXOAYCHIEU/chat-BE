package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.admin.notification.AdminNotificationBroadcastResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryAdminNotification {

    Page<AdminNotificationBroadcastResponse> getSentBroadcasts(String keyword, Pageable pageable);
}