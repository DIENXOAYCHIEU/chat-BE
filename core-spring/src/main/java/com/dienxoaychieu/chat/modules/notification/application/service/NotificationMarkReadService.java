package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.infrastructure.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationStateHelper;

// Đánh dấu đã đọc một thông báo cụ thể
@Service("notificationMarkReadService")
@RequiredArgsConstructor
public class NotificationMarkReadService implements UpdateUseCase<NotificationResponse, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationMapper notificationMapper;
    private final NotificationStateHelper stateHelper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Đánh dấu một thông báo là đã đọc và phát sự kiện realtime nếu trạng thái thay đổi
    @Override
    @Transactional
    public NotificationResponse update(Long notificationId) {
        User currentUser = baseUserService.getCurrentUser();
        Notification notification = stateHelper.findNotificationOrThrow(notificationId);
        NotificationRecipient state = stateHelper.getOrCreateRecipientState(notification, currentUser);

        boolean statusChanged = false;
        if (!state.isRead()) {
            state.setRead(true);
            state.setReadAt(LocalDateTime.now());
            state = recipientRepository.save(state);
            statusChanged = true;
        }

        NotificationResponse response = notificationMapper.toNotificationResponse(notification, state);
        if (statusChanged) {
            realtimeHelper.sendToUser(currentUser.getUsername(), NotificationRealtimeEvents.NOTIFICATION_READ, response);
        }
        return response;
    }
}
