package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryNotification;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationStateHelper;
import java.util.List;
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
    private final NotificationRecipientRepository recipientRepository;
    private final IBaseUserService userQueryService;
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

    // Lọc danh sách thông báo theo NotificationTypeEnum
    @Override
    public Page<NotificationResponse> getMyNotificationsByType(NotificationTypeEnum type, Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();

        Page<Notification> page = notificationRepository.findByTypeForUser(
                currentUser.getId(),
                currentUser.getCreatedAt(),
                type,
                NotificationTargetEnum.SPECIFIC,
                NotificationTargetEnum.ALL,
                pageable
        );

        return stateHelper.mapPageWithRecipientStates(page, currentUser.getId());
    }

    @Override
    public List<Long> getSentPendingFriendRequestIds() {
        User currentUser = userQueryService.getCurrentUser();
        return recipientRepository.findPendingRecipientIdsBySenderId(
                currentUser.getId(),
                NotificationTypeEnum.FRIEND_REQUEST,
                NotificationStatusEnum.PENDING
        );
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

    @Override
    public NotificationRecipient getPendingFriendRequest(Long senderId, Long recipientId) {
        return recipientRepository
                .findPendingFriendRequest(
                        senderId,
                        recipientId,
                        NotificationTypeEnum.FRIEND_REQUEST,
                        NotificationStatusEnum.PENDING
                )
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lời mời kết bạn đang chờ để thu hồi."));
    }
}
