package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationRespondRequest;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.validators.RoomMemberValidator;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý chấp nhận hoặc từ chối lời mời trực tiếp vào nhóm
@Service("roomUpdateMemberService")
@RequiredArgsConstructor
public class RoomUpdateMemberService implements IUpdate<NotificationResponse, NotificationRespondRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService userQueryService;
    private final NotificationMapper notificationMapper;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomMemberValidator roomMemberValidator;

    @Override
    @Transactional
    public NotificationResponse update(NotificationRespondRequest request) {
        User currentUser = userQueryService.getCurrentUser();

        NotificationRecipient recipientRecord = recipientRepository
                .findByNotificationIdAndRecipientId(request.getNotificationId(), currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lời mời tham gia nhóm."));

        Notification notification = recipientRecord.getNotification();
        roomMemberValidator.validateGroupInviteResponse(notification, request.getStatus());

        notification.setStatus(request.getStatus());
        notificationRepository.save(notification);

        recipientRecord.setRead(true);
        if (recipientRecord.getReadAt() == null) {
            recipientRecord.setReadAt(LocalDateTime.now());
        }
        recipientRepository.save(recipientRecord);

        if (request.getStatus() == NotificationStatusEnum.ACCEPTED) {
            if (notification.getRoomId() == null) {
                throw new BadRequestException("Lời mời không gắn với phòng trò chuyện hợp lệ.");
            }
            Room room = roomQueryService.findEntityById(notification.getRoomId());
            roomMemberValidator.validateGroupRoom(room, "Phòng trò chuyện không phải là nhóm.");
            memberManagementHelper.acceptGroupInvite(room, currentUser, notification.getSender());
        }

        return notificationMapper.toNotificationResponse(notification, recipientRecord);
    }
}
