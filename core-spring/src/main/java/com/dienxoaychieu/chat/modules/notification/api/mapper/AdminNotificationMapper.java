package com.dienxoaychieu.chat.modules.notification.api.mapper;

import com.dienxoaychieu.chat.modules.notification.api.dto.response.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

// Chuyển đổi thông báo quản trị sang DTO phản hồi và thống kê phát sóng
@Component
@RequiredArgsConstructor
public class AdminNotificationMapper {

    private final ModelMapper modelMapper;

    public AdminNotificationResponse toAdminNotificationResponse(Notification notification) {
        if (notification == null) {
            return null;
        }
        AdminNotificationResponse response = modelMapper.map(notification, AdminNotificationResponse.class);
        User sender = notification.getSender();
        if (sender != null) {
            response.setSenderId(sender.getId());
            response.setSenderName(sender.getName());
            response.setSenderAvatar(sender.getAvatar());
        } else {
            response.setSenderId(null);
            response.setSenderName(AppConstants.SYSTEM_SENDER_NAME);
            response.setSenderAvatar(null);
        }
        response.setIsRead(false);
        response.setReadAt(null);
        return response;
    }

    public AdminNotificationBroadcastResponse toBroadcastResponse(
            Notification notification,
            NotificationTargetEnum targetScope,
            long totalRecipients,
            long readCount
    ) {
        if (notification == null) {
            return null;
        }

        AdminNotificationBroadcastResponse response =
                modelMapper.map(notification, AdminNotificationBroadcastResponse.class);
        response.setBroadcastId(notification.getId());
        response.setTargetScope(targetScope);
        response.setTotalRecipients(totalRecipients);
        response.setReadCount(readCount);

        if (notification.getSender() != null) {
            response.setCreatedByUsername(notification.getSender().getUsername());
        }

        return response;
    }
}
