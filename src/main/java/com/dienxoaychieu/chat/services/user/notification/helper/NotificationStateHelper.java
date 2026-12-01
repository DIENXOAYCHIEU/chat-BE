package com.dienxoaychieu.chat.services.user.notification.helper;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.mappers.user.NotificationMapper;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationStateHelper {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;

    public Notification findNotificationOrThrow(Long notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));
    }

    public NotificationRecipient getOrCreateRecipientState(Notification notification, User currentUser) {
        return recipientRepository
                .findByNotificationIdAndRecipientId(notification.getId(), currentUser.getId())
                .orElseGet(() -> {
                    if (notification.getTargetType() != NotificationTargetEnum.ALL) {
                        throw new ForbiddenException("Bạn không có quyền thao tác với thông báo này");
                    }
                    return NotificationRecipient.builder()
                            .notification(notification)
                            .recipient(currentUser)
                            .build();
                });
    }

    public Page<NotificationResponse> mapPageWithRecipientStates(Page<Notification> page, Long userId) {
        List<Long> notificationIds = page.getContent().stream()
                .map(Notification::getId)
                .toList();

        Map<Long, NotificationRecipient> stateMap = notificationIds.isEmpty()
                ? Collections.emptyMap()
                : recipientRepository.findAllByUserIdAndNotificationIds(userId, notificationIds).stream()
                        .collect(Collectors.toMap(
                                nr -> nr.getNotification().getId(),
                                Function.identity()
                        ));

        return page.map(notification ->
                notificationMapper.toNotificationResponse(notification, stateMap.get(notification.getId()))
        );
    }
}
