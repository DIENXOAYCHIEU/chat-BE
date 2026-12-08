package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.request.NotificationRespondRequest;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.application.helper.FriendRequestValidator;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.infrastructure.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationContactHelper;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationStateHelper;

// Xử lý phản hồi chấp nhận hoặc từ chối lời mời kết bạn
@Service("notificationFriendRespondService")
@RequiredArgsConstructor
public class NotificationFriendRespondService implements UpdateUseCase<NotificationResponse, NotificationRespondRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationMapper notificationMapper;
    private final NotificationStateHelper stateHelper;
    private final NotificationContactHelper contactHelper;
    private final NotificationRealtimeHelper realtimeHelper;
    private final FriendRequestValidator friendRequestValidator;

    // Xử lý chấp nhận hoặc từ chối lời mời kết bạn, cập nhật trạng thái và thiết lập bạn bè 2 chiều nếu đồng ý
    @Override
    @Transactional
    public NotificationResponse update(NotificationRespondRequest request) {
        User currentUser = baseUserService.getCurrentUser();

        Notification notification = stateHelper.findNotificationOrThrow(request.getNotificationId());

        NotificationRecipient recipientRecord = recipientRepository
                .findByNotificationIdAndRecipientId(notification.getId(), currentUser.getId())
                .orElseThrow(() -> new ForbiddenException("Bạn không có quyền phản hồi thông báo này"));

        friendRequestValidator.validateRespondable(notification, request.getStatus());

        notification.setStatus(request.getStatus());
        recipientRecord.setRead(true);
        recipientRecord.setReadAt(LocalDateTime.now());

        notificationRepository.save(notification);
        recipientRepository.save(recipientRecord);

        NotificationResponse response = notificationMapper.toNotificationResponse(notification, recipientRecord);
        if (notification.getSender() != null) {
            realtimeHelper.sendToUser(
                    notification.getSender().getUsername(),
                    NotificationRealtimeEvents.NOTIFICATION_UPDATED,
                    response
            );
        }

        if (request.getStatus() == NotificationStatusEnum.ACCEPTED && notification.getSender() != null) {
            contactHelper.establishMutualFriendship(currentUser, notification.getSender());
        }

        return response;
    }
}
