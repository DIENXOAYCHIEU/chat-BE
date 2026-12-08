package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.request.NotificationRespondRequest;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Xử lý chấp nhận hoặc từ chối lời mời trực tiếp vào nhóm
@Service("roomUpdateMemberService")
@RequiredArgsConstructor
public class RoomUpdateMemberService implements UpdateUseCase<NotificationResponse, NotificationRespondRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService userQueryService;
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
