package com.dienxoaychieu.chat.modules.notification.application.helper;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Truy vấn và kiểm tra quyền sở hữu bản ghi trạng thái thông báo của người nhận
@Component
@RequiredArgsConstructor
public class NotificationStateHelper {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;

    // Tìm thông báo theo ID (ném lỗi 404 nếu không tồn tại hoặc đã xóa mềm)
    public Notification findNotificationOrThrow(Long notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));
    }

    // Lấy bản ghi trạng thái của user với thông báo (tự khởi tạo nếu là thông báo toàn cục ALL chưa từng tương tác)
    public NotificationRecipient getOrCreateRecipientState(Notification notification, User currentUser) {
        return recipientRepository
                .findByNotificationIdAndRecipientId(notification.getId(), currentUser.getId())
                .orElseGet(() -> {
                    if (notification.getTargetType() != NotificationTargetEnum.ALL) {
                        throw new ForbiddenException("Bạn không có quyền thao tác với thông báo này");
                    }
                    return NotificationRecipient.builder()
                            .notification(notification)
                            .recipient(currentUser)
                            .build();
                });
    }

    // Ánh xạ danh sách phân trang Notification kèm trạng thái đọc (isRead, readAt) của user theo lô để tránh N+1 query
    public Page<NotificationResponse> mapPageWithRecipientStates(Page<Notification> page, Long userId) {
        List<Long> notificationIds = page.getContent().stream()
                .map(Notification::getId)
                .toList();

        Map<Long, NotificationRecipient> stateMap = notificationIds.isEmpty()
                ? Collections.emptyMap()
                : recipientRepository.findAllByUserIdAndNotificationIds(userId, notificationIds).stream()
                        .collect(Collectors.toMap(
                                nr -> nr.getNotification().getId(),
                                Function.identity(),
                                (existing, replacement) -> existing
                        ));

        return page.map(notification ->
                notificationMapper.toNotificationResponse(notification, stateMap.get(notification.getId()))
        );
    }
}
