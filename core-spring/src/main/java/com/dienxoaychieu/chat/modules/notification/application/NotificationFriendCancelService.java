package com.dienxoaychieu.chat.modules.notification.application;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.model.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.model.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.infrastructure.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Hủy lời mời kết bạn đã gửi và thu hồi thông báo phía người nhận
@Service("notificationFriendCancelService")
@RequiredArgsConstructor
public class NotificationFriendCancelService implements DeleteUseCase<Void, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationQueryService notificationQueryService;
    private final UserQueryService baseUserService;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Thu hồi lời mời kết bạn đang chờ: xóa cứng bản ghi DB và gửi sự kiện realtime để gỡ khỏi giao diện người nhận
    @Override
    @Transactional
    public Void delete(Long targetUserId) {
        User currentUser = baseUserService.getCurrentUser();
        User targetUser = baseUserService.findById(targetUserId);

        NotificationRecipient recipientRecord = notificationQueryService.getPendingFriendRequest(
                currentUser.getId(),
                targetUser.getId()
        );
        Notification notification = recipientRecord.getNotification();

        // 1. Map DTO trước khi xóa khỏi DB để gửi WebSocket
        NotificationResponse response = notificationMapper.toNotificationResponse(notification, recipientRecord);

        // 2. Xóa cứng bản ghi con trước, bản ghi cha sau để tránh lỗi khóa ngoại
        recipientRepository.hardDeleteById(recipientRecord.getId());
        notificationRepository.hardDeleteById(notification.getId());

        // 3. Thông báo real-time để người nhận gỡ lời mời khỏi giao diện
        realtimeHelper.sendToUser(targetUser.getUsername(), NotificationRealtimeEvents.NOTIFICATION_DELETED, response);

        return null;
    }
}
