package com.dienxoaychieu.chat.services.notification;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.dtos.notification.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryNotification;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.services.notification.helper.NotificationStateHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationQueryService implements IQueryNotification {

    private final NotificationRepository notificationRepository;
    private final IQueryUser userQueryService;
    private final NotificationStateHelper stateHelper;

    @Override
    public Page<NotificationResponse> getMyNotifications(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();

        Page<Notification> page = notificationRepository.findAllForUser(
                currentUser.getId(),
                currentUser.getCreatedAt(),
                NotificationTargetEnum.SPECIFIC,
                NotificationTargetEnum.ALL,
                pageable
        );

        return stateHelper.mapPageWithRecipientStates(page, currentUser.getId());
    }

    @Override
    public Page<NotificationResponse> getPendingFriendRequests(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();

        Page<Notification> page = notificationRepository.findPendingFriendRequests(
                currentUser.getId(),
                NotificationTypeEnum.FRIEND_REQUEST,
                NotificationStatusEnum.PENDING,
                pageable
        );

        return stateHelper.mapPageWithRecipientStates(page, currentUser.getId());
    }

    @Override
    public NotificationUnreadCountResponse getUnreadCount() {
        User currentUser = userQueryService.getCurrentUser();
        long count = notificationRepository.countUnreadForUser(
                currentUser.getId(),
                currentUser.getCreatedAt(),
                NotificationTargetEnum.SPECIFIC,
                NotificationTargetEnum.ALL
        );
        return NotificationUnreadCountResponse.builder()
                .unreadCount(count)
                .build();
    }
}
