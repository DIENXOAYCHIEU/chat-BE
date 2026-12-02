package com.dienxoaychieu.chat.modules.admin.services.dashboard;

import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.admin.dtos.dashboard.DashboardOverviewResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.dashboard.GrowthStatResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.dashboard.StorageStatResponse;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.modules.admin.interfaces.IQueryAdminDashboard;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardQueryService implements IQueryAdminDashboard {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final MessageRepository messageRepository;
    private final ModerationAlertRepository moderationAlertRepository;

    @Override
    public DashboardOverviewResponse getOverview() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime onlineThreshold = LocalDateTime.now().minusMinutes(5);

        return DashboardOverviewResponse.builder()
                .totalUsers(userRepository.count())
                .activeUsersToday(userRepository.countByLastActiveAtAfter(startOfToday))
                .onlineUsersNow(userRepository.countByLastActiveAtAfter(onlineThreshold))
                .lockedUsers(userRepository.countByIsLockedTrue())
                .totalRooms(roomRepository.count())
                .totalGroupRooms(roomRepository.countByType(RoomTypeEnum.GROUP))
                .totalMessages(messageRepository.count())
                .messagesToday(messageRepository.countByCreatedAtAfter(startOfToday))
                .pendingModerationAlerts(moderationAlertRepository.countByStatus(ModerationStatusEnum.PENDING))
                .build();
    }

    @Override
    public List<GrowthStatResponse> getGrowthStats(LocalDate fromDate, LocalDate toDate, String groupBy) {
        if (fromDate.isAfter(toDate)) {
            throw new BadRequestException("Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }

        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime end = toDate.atTime(LocalTime.MAX);

        Map<LocalDate, Long> userMap = toDateCountMap(userRepository.countNewUsersGroupedByDate(start, end));
        Map<LocalDate, Long> messageMap = toDateCountMap(messageRepository.countNewMessagesGroupedByDate(start, end));
        Map<LocalDate, Long> roomMap = toDateCountMap(roomRepository.countNewRoomsGroupedByDate(start, end));

        List<GrowthStatResponse> result = new ArrayList<>();
        for (LocalDate date = fromDate; !date.isAfter(toDate); date = date.plusDays(1)) {
            result.add(GrowthStatResponse.builder()
                    .date(date)
                    .newUsers(userMap.getOrDefault(date, 0L))
                    .newMessages(messageMap.getOrDefault(date, 0L))
                    .newRooms(roomMap.getOrDefault(date, 0L))
                    .build());
        }
        return result;
    }

    @Override
    public StorageStatResponse getStorageStats() {
        return StorageStatResponse.builder()
                .totalFiles(0L)
                .totalSizeBytes(0L)
                .imageCount(0L)
                .imageSizeBytes(0L)
                .videoCount(0L)
                .videoSizeBytes(0L)
                .documentCount(0L)
                .documentSizeBytes(0L)
                .build();
    }

    private Map<LocalDate, Long> toDateCountMap(List<Object[]> rows) {
        Map<LocalDate, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            LocalDate date = (row[0] instanceof Date sqlDate)
                    ? sqlDate.toLocalDate()
                    : LocalDate.parse(row[0].toString());
            long count = ((Number) row[1]).longValue();
            map.put(date, count);
        }
        return map;
    }
}