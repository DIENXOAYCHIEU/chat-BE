package com.dienxoaychieu.chat.modules.analytics.application;

import com.dienxoaychieu.chat.modules.analytics.api.dto.DashboardOverviewResponse;
import com.dienxoaychieu.chat.modules.analytics.api.dto.GrowthStatResponse;
import com.dienxoaychieu.chat.modules.analytics.api.dto.StorageStatResponse;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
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

// Tổng hợp số liệu thống kê người dùng, phòng chat, tin nhắn và dung lượng tệp
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardQueryService {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final MessageRepository messageRepository;
    private final ModerationAlertRepository moderationAlertRepository;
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

    // Thống kê tổng số lượng và dung lượng lưu trữ thực tế theo từng loại tệp đính kèm
    public StorageStatResponse getStorageStats() {
        StorageAccumulator accumulator = new StorageAccumulator();
        for (Object[] row : messageRepository.aggregateStorageStatsByType()) {
            accumulator.add((MessageTypeEnum) row[0], ((Number) row[1]).longValue(), ((Number) row[2]).longValue());
        }
        return accumulator.toResponse();
    }

    private static class StorageAccumulator {
        private long imageCount;
        private long imageSize;
        private long videoCount;
        private long videoSize;
        private long audioCount;
        private long audioSize;
        private long documentCount;
        private long documentSize;

        void add(MessageTypeEnum type, long count, long bytes) {
            switch (type) {
                case IMAGE -> {
                    imageCount += count;
                    imageSize += bytes;
                }
                case VIDEO -> {
                    videoCount += count;
                    videoSize += bytes;
                }
                case AUDIO -> {
                    audioCount += count;
                    audioSize += bytes;
                }
                case FILE -> {
                    documentCount += count;
                    documentSize += bytes;
                }
                default -> {
                }
            }
        }

        StorageStatResponse toResponse() {
            long totalFiles = imageCount + videoCount + audioCount + documentCount;
            long totalSizeBytes = imageSize + videoSize + audioSize + documentSize;
            return StorageStatResponse.builder()
                    .totalFiles(totalFiles)
                    .totalSizeBytes(totalSizeBytes)
                    .imageCount(imageCount)
                    .imageSizeBytes(imageSize)
                    .videoCount(videoCount)
                    .videoSizeBytes(videoSize)
                    .audioCount(audioCount)
                    .audioSizeBytes(audioSize)
                    .documentCount(documentCount)
                    .documentSizeBytes(documentSize)
                    .build();
        }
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
