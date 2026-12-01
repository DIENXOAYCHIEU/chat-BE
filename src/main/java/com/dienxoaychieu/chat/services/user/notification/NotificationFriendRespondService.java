package com.dienxoaychieu.chat.services.user.notification;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.dtos.notification.NotificationRespondRequest;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.NotificationMapper;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationContactHelper;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationStateHelper;
import com.dienxoaychieu.chat.websocket.WebSocketEvents;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationFriendRespondService")
@RequiredArgsConstructor
public class NotificationFriendRespondService implements IUpdate<NotificationResponse, NotificationRespondRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final IQueryUser userQueryService;
    private final NotificationMapper notificationMapper;
    private final NotificationStateHelper stateHelper;
    private final NotificationContactHelper contactHelper;
    private final NotificationRealtimeHelper realtimeHelper;

    @Override
    @Transactional
    public NotificationResponse update(NotificationRespondRequest request) {
        User currentUser = userQueryService.getCurrentUser();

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
                    WebSocketEvents.NOTIFICATION_UPDATED,
                    response
            );
        }

        if (request.getStatus() == NotificationStatusEnum.ACCEPTED && notification.getSender() != null) {
            contactHelper.establishMutualFriendship(currentUser, notification.getSender());
        }

        return response;
    }
}
