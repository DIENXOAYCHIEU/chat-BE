package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationContactHelper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tạo và gửi thông báo lời mời kết bạn mới
@Service("notificationFriendCreateService")
@RequiredArgsConstructor
public class NotificationFriendCreateService implements ICreate<NotificationResponse, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final BaseUserService baseUserService;
    private final NotificationMapper notificationMapper;
    private final NotificationContactHelper contactHelper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Kiểm tra điều kiện hợp lệ, tạo thông báo lời mời kết bạn và đẩy realtime tới người nhận
    @Override
    @Transactional
    public NotificationResponse create(Long targetUserId) {
        User currentUser = baseUserService.getCurrentUser();
        User targetUser = baseUserService.findById(targetUserId);

        contactHelper.validateFriendRequestEligibility(currentUser.getId(), targetUserId);

        Notification notification = Notification.builder()
                .sender(currentUser)
                .targetType(NotificationTargetEnum.SPECIFIC)
                .type(NotificationTypeEnum.FRIEND_REQUEST)
                .status(NotificationStatusEnum.PENDING)
                .title("Lời mời kết bạn")
                .content(currentUser.getName() + " đã gửi cho bạn lời mời kết bạn.")
                .build();

        Notification savedNotification = notificationRepository.save(notification);

        NotificationRecipient recipientRecord = NotificationRecipient.builder()
                .notification(savedNotification)
                .recipient(targetUser)
                .build();

        NotificationRecipient savedRecipient = recipientRepository.save(recipientRecord);

        NotificationResponse response = notificationMapper.toNotificationResponse(savedNotification, savedRecipient);
        realtimeHelper.sendToUser(targetUser.getUsername(), response);
        return response;
    }
}
