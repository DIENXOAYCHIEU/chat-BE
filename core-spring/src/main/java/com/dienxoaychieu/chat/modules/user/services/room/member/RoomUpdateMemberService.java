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

    @Override
    @Transactional
    public NotificationResponse update(NotificationRespondRequest request) {
        User currentUser = userQueryService.getCurrentUser();

        NotificationRecipient recipientRecord = recipientRepository
                .findByNotificationIdAndRecipientId(request.getNotificationId(), currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lời mời tham gia nhóm."));

        Notification notification = recipientRecord.getNotification();
        validateGroupInvite(notification, request.getStatus());

        notification.setStatus(request.getStatus());
        notificationRepository.save(notification);

        recipientRecord.setRead(true);
        if (recipientRecord.getReadAt() == null) {
            recipientRecord.setReadAt(LocalDateTime.now());
        }
        recipientRepository.save(recipientRecord);

        if (request.getStatus() == NotificationStatusEnum.ACCEPTED) {
            Room room = validateAndGetGroupRoom(notification.getRoomId());
            memberManagementHelper.acceptGroupInvite(room, currentUser, notification.getSender());
        }

        return notificationMapper.toNotificationResponse(notification, recipientRecord);
    }

    private void validateGroupInvite(Notification notification, NotificationStatusEnum status) {
        if (notification.getType() != NotificationTypeEnum.GROUP_INVITE) {
            throw new BadRequestException("Thông báo này không phải là lời mời vào nhóm.");
        }
        if (notification.getStatus() != NotificationStatusEnum.PENDING) {
            throw new BadRequestException("Lời mời tham gia nhóm này đã được xử lý trước đó.");
        }
        if (status != NotificationStatusEnum.ACCEPTED && status != NotificationStatusEnum.REJECTED) {
            throw new BadRequestException("Trạng thái phản hồi không hợp lệ.");
        }
    }

    private Room validateAndGetGroupRoom(Long roomId) {
        if (roomId == null) {
            throw new BadRequestException("Lời mời không gắn với phòng trò chuyện hợp lệ.");
        }
        Room room = roomQueryService.findEntityById(roomId);
        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Phòng trò chuyện không phải là nhóm.");
        }
        return room;
    }
}
