package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationStateHelper;

// Truy vấn danh sách thông báo và đếm số lượng chưa đọc
@Service("notificationQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationStateHelper stateHelper;

    // Lấy danh sách tất cả thông báo của người dùng hiện tại (cá nhân + toàn cục) kèm trạng thái đọc
    public Page<NotificationResponse> getMyNotifications(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

        Page<Notification> page = notificationRepository.findAllForUser(
                currentUser.getId(),
                currentUser.getCreatedAt(),
                NotificationTargetEnum.SPECIFIC,
                NotificationTargetEnum.ALL,
                pageable
        );

        return stateHelper.mapPageWithRecipientStates(page, currentUser.getId());
    }

    // Lọc danh sách thông báo của người dùng hiện tại theo loại thông báo (NotificationTypeEnum)
    public Page<NotificationResponse> getMyNotificationsByType(NotificationTypeEnum type, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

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

    // Lấy danh sách ID người nhận mà người dùng hiện tại đã gửi lời mời kết bạn và đang chờ phản hồi
    public List<Long> getSentPendingFriendRequestIds() {
        User currentUser = baseUserService.getCurrentUser();
        return recipientRepository.findPendingRecipientIdsBySenderId(
                currentUser.getId(),
                NotificationTypeEnum.FRIEND_REQUEST,
                NotificationStatusEnum.PENDING
        );
    }

    // Đếm tổng số thông báo chưa đọc của người dùng hiện tại
    public NotificationUnreadCountResponse getUnreadCount() {
        User currentUser = baseUserService.getCurrentUser();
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

    // Tìm bản ghi lời mời kết bạn đang chờ xử lý giữa người gửi và người nhận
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
