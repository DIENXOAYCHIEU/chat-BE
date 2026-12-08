package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.application.helper.FriendRequestValidator;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationRealtimeHelper;

// Tạo và gửi thông báo lời mời kết bạn mới
@Service("notificationFriendCreateService")
@RequiredArgsConstructor
public class NotificationFriendCreateService implements CreateUseCase<NotificationResponse, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationMapper notificationMapper;
    private final FriendRequestValidator friendRequestValidator;
    private final NotificationRealtimeHelper realtimeHelper;

    // Kiểm tra điều kiện hợp lệ, tạo thông báo lời mời kết bạn và đẩy realtime tới người nhận
    @Override
    @Transactional
    public NotificationResponse create(Long targetUserId) {
        User currentUser = baseUserService.getCurrentUser();
        User targetUser = baseUserService.findById(targetUserId);

        friendRequestValidator.validateEligibility(currentUser.getId(), targetUserId);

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
