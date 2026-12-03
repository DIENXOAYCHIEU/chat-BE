package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryNotification;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationFriendCancelService")
@RequiredArgsConstructor
public class NotificationFriendCancelService implements IDelete<Void, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final IQueryNotification notificationQueryService;
    private final IBaseUserService baseUserService;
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
        realtimeHelper.sendToUser(targetUser.getUsername(), RealtimeEvents.NOTIFICATION_DELETED, response);

        return null;
    }
}
