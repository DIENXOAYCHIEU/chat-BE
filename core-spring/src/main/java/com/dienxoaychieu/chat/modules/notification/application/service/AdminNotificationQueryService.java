package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.modules.notification.api.mapper.AdminNotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Truy vấn lịch sử thông báo do quản trị viên đã phát hành
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminNotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserRepository userRepository;
    private final AdminNotificationMapper adminNotificationMapper;

    // Lấy danh sách thông báo Admin đã phát hành kèm thống kê tổng số người nhận và số người đã đọc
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
