package com.dienxoaychieu.chat.services.admin.notification;

import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminRevokeNotificationService implements IDelete<Void, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;

    @Override
    @Transactional
    public Void delete(Long broadcastId) {
        Notification notification = notificationRepository.findById(broadcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo hệ thống"));

        recipientRepository.deleteAllByNotificationId(broadcastId);
        notificationRepository.delete(notification);
        return null;
    }
}