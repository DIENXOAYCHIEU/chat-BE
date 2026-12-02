package com.dienxoaychieu.chat.modules.admin.interfaces;

import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationBroadcastResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryAdminNotification {

    Page<AdminNotificationBroadcastResponse> getSentBroadcasts(String keyword, Pageable pageable);
}