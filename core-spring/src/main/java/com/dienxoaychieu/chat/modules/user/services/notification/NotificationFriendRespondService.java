package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationRespondRequest;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationContactHelper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationStateHelper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý phản hồi chấp nhận hoặc từ chối lời mời kết bạn
@Service("notificationFriendRespondService")
@RequiredArgsConstructor
public class NotificationFriendRespondService implements IUpdate<NotificationResponse, NotificationRespondRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final BaseUserService baseUserService;
    private final NotificationMapper notificationMapper;
    private final NotificationStateHelper stateHelper;
    private final NotificationContactHelper contactHelper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Xử lý chấp nhận hoặc từ chối lời mời kết bạn, cập nhật trạng thái và thiết lập bạn bè 2 chiều nếu đồng ý
    @Override
    @Transactional
    public NotificationResponse update(NotificationRespondRequest request) {
        User currentUser = baseUserService.getCurrentUser();

        if (request.getStatus() != NotificationStatusEnum.ACCEPTED
                && request.getStatus() != NotificationStatusEnum.REJECTED) {
            throw new BadRequestException("Trạng thái phản hồi không hợp lệ");
        }

        Notification notification = stateHelper.findNotificationOrThrow(request.getNotificationId());

        NotificationRecipient recipientRecord = recipientRepository
                .findByNotificationIdAndRecipientId(notification.getId(), currentUser.getId())
                .orElseThrow(() -> new ForbiddenException("Bạn không có quyền phản hồi thông báo này"));

        if (notification.getType() != NotificationTypeEnum.FRIEND_REQUEST) {
            throw new BadRequestException("Thông báo này không phải lời mời kết bạn");
        }

        if (notification.getStatus() != NotificationStatusEnum.PENDING) {
            throw new BadRequestException("Lời mời kết bạn này đã được xử lý trước đó");
        }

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
