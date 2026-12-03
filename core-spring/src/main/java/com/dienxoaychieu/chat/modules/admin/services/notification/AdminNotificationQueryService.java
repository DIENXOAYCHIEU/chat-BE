package com.dienxoaychieu.chat.modules.admin.services.notification;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.modules.admin.interfaces.IQueryAdminNotification;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminNotificationMapper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminNotificationQueryService implements IQueryAdminNotification {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserRepository userRepository;
    private final AdminNotificationMapper adminNotificationMapper;

    // Lấy danh sách thông báo Admin đã phát hành kèm thống kê tổng số người nhận và số người đã đọc
    @Override
    public Page<AdminNotificationBroadcastResponse> getSentBroadcasts(String keyword, Pageable pageable) {
        Page<Notification> page = notificationRepository.findAdminBroadcasts(keyword, pageable);
        if (page.isEmpty()) {
            return Page.empty(pageable);
        }

        List<Long> notificationIds = page.getContent().stream()
                .map(Notification::getId)
                .toList();

        Map<Long, NotificationStats> statsMap = recipientRepository.getStatsByNotificationIds(notificationIds)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> new NotificationStats(
                                ((Number) row[1]).longValue(),
                                row[2] != null ? ((Number) row[2]).longValue() : 0L
                        ),
                        (existing, replacement) -> existing
                ));

        return page.map(notification -> {
            NotificationStats stats = statsMap.getOrDefault(notification.getId(), new NotificationStats(0L, 0L));
            NotificationTargetEnum scope = notification.getTargetType();

            long totalRecipients = (scope == NotificationTargetEnum.ALL)
                    ? userRepository.countActiveUsersAt(notification.getCreatedAt())
                    : stats.totalRecipients();

            return adminNotificationMapper.toBroadcastResponse(
                    notification,
                    scope,
                    totalRecipients,
                    stats.readCount()
            );
        });
    }

    private record NotificationStats(long totalRecipients, long readCount) {}
}
