package com.dienxoaychieu.chat.services.user.notification;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.common.enums.RoleEnum;
import com.dienxoaychieu.chat.dtos.notification.NotificationAdminCreateRequest;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.NotificationMapper;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationRealtimeHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationAdminCreateService")
@RequiredArgsConstructor
public class NotificationAdminCreateService implements ICreate<NotificationResponse, NotificationAdminCreateRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final IQueryUser userQueryService;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    @Override
    @Transactional
    public NotificationResponse create(NotificationAdminCreateRequest request) {
        User currentUser = userQueryService.getCurrentUser();

        if (currentUser.getRole() != RoleEnum.ADMIN && currentUser.getRole() != RoleEnum.DEV) {
            throw new ForbiddenException("Bạn không có quyền gửi thông báo hệ thống");
        }

        if (request.getTargetType() == NotificationTargetEnum.SPECIFIC
                && (request.getRecipientIds() == null || request.getRecipientIds().isEmpty())) {
            throw new BadRequestException("Vui lòng chọn ít nhất một người nhận thông báo");
        }

        Notification notification = Notification.builder()
                .sender(currentUser)
                .targetType(request.getTargetType())
                .type(request.getType() != null ? request.getType() : NotificationTypeEnum.ADMIN_ANNOUNCEMENT)
                .status(NotificationStatusEnum.NONE)
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        Notification savedNotification = notificationRepository.save(notification);

        List<User> recipients = List.of();
        if (request.getTargetType() == NotificationTargetEnum.SPECIFIC) {
            recipients = userQueryService.findAllByIds(request.getRecipientIds());
            List<NotificationRecipient> recipientRecords = recipients.stream()
                    .map(user -> NotificationRecipient.builder()
                            .notification(savedNotification)
                            .recipient(user)
                            .build())
                    .toList();
            recipientRepository.saveAll(recipientRecords);
        }

        NotificationResponse response = notificationMapper.toNotificationResponse(savedNotification);
        if (request.getTargetType() == NotificationTargetEnum.ALL) {
            realtimeHelper.sendToAll(response);
        } else {
            realtimeHelper.sendToUsers(
                    recipients.stream().map(User::getUsername).toList(),
                    response
            );
        }
        return response;
    }
}
