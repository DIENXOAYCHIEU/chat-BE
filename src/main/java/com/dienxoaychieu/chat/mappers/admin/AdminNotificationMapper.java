package com.dienxoaychieu.chat.mappers.admin;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.dtos.admin.notification.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.entities.Notification;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminNotificationMapper {

    private final ModelMapper modelMapper;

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

    public Page<AdminNotificationBroadcastResponse> toBroadcastResponsePage(
            Page<AdminNotificationBroadcastResponse> page
    ) {
        return page;
    }
}