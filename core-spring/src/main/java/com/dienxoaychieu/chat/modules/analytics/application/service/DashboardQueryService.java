package com.dienxoaychieu.chat.modules.analytics.application.service;

import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.modules.analytics.api.dto.response.DashboardOverviewResponse;
import com.dienxoaychieu.chat.modules.analytics.api.dto.response.GrowthStatResponse;
import com.dienxoaychieu.chat.modules.analytics.api.dto.response.StorageStatResponse;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tổng hợp số liệu thống kê (chỉ đọc) bằng JdbcClient để không phụ thuộc chéo vào Repository của module khác
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardQueryService {

    private final JdbcClient jdbcClient;

    public DashboardOverviewResponse getOverview() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime onlineThreshold = LocalDateTime.now().minusMinutes(5);

        return DashboardOverviewResponse.builder()
                .totalUsers(count("SELECT COUNT(*) FROM users WHERE deleted_at IS NULL"))
                .activeUsersToday(count(
                        "SELECT COUNT(*) FROM users WHERE deleted_at IS NULL AND last_active_at > :ts",
                        "ts", startOfToday))
                .onlineUsersNow(count(
                        "SELECT COUNT(*) FROM users WHERE deleted_at IS NULL AND last_active_at > :ts",
                        "ts", onlineThreshold))
                .lockedUsers(count("SELECT COUNT(*) FROM users WHERE deleted_at IS NULL AND is_locked = true"))
                .totalRooms(count("SELECT COUNT(*) FROM rooms"))
                .totalGroupRooms(count("SELECT COUNT(*) FROM rooms WHERE type = 'GROUP'"))
                .totalMessages(count("SELECT COUNT(*) FROM messages"))
                .messagesToday(count(
                        "SELECT COUNT(*) FROM messages WHERE created_at > :ts",
                        "ts", startOfToday))
                .pendingModerationAlerts(count(
                        "SELECT COUNT(*) FROM moderation_alerts WHERE deleted_at IS NULL AND status = 'PENDING'"))
                .build();
    }

    public List<GrowthStatResponse> getGrowthStats(LocalDate fromDate, LocalDate toDate, String groupBy) {
        if (fromDate.isAfter(toDate)) {
            throw new BadRequestException("Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }

        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime end = toDate.atTime(LocalTime.MAX);

        Map<LocalDate, Long> userMap = queryDateCounts(
                "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM users "
                        + "WHERE deleted_at IS NULL AND created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
                start, end);
        Map<LocalDate, Long> messageMap = queryDateCounts(
                "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM messages "
                        + "WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
                start, end);
        Map<LocalDate, Long> roomMap = queryDateCounts(
                "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM rooms "
                        + "WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
                start, end);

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
        String sql = "SELECT type, COUNT(*) AS total_count, COALESCE(SUM(file_size), 0) AS total_bytes "
                + "FROM messages WHERE is_deleted = false AND type IN ('IMAGE', 'VIDEO', 'AUDIO', 'FILE') "
                + "GROUP BY type";

        jdbcClient.sql(sql)
                .query((rs, rowNum) -> {
                    accumulator.add(
                            rs.getString("type"),
                            rs.getLong("total_count"),
                            rs.getLong("total_bytes")
                    );
                    return null;
                })
                .list();

        return accumulator.toResponse();
    }

    private long count(String sql) {
        Long value = jdbcClient.sql(sql).query(Long.class).single();
        return value != null ? value : 0L;
    }

    private long count(String sql, String paramName, Object paramValue) {
        Long value = jdbcClient.sql(sql).param(paramName, paramValue).query(Long.class).single();
        return value != null ? value : 0L;
    }

    private Map<LocalDate, Long> queryDateCounts(String sql, LocalDateTime start, LocalDateTime end) {
        Map<LocalDate, Long> map = new HashMap<>();
        jdbcClient.sql(sql)
                .param("start", start)
                .param("end", end)
                .query((rs, rowNum) -> {
                    Date sqlDate = rs.getDate("statDate");
                    LocalDate date = sqlDate != null
                            ? sqlDate.toLocalDate()
                            : LocalDate.parse(rs.getString("statDate"));
                    map.put(date, rs.getLong("total"));
                    return null;
                })
                .list();
        return map;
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

        void add(String type, long count, long bytes) {
            if (type == null) {
                return;
            }
            switch (type) {
                case "IMAGE" -> {
                    imageCount += count;
                    imageSize += bytes;
                }
                case "VIDEO" -> {
                    videoCount += count;
                    videoSize += bytes;
                }
                case "AUDIO" -> {
                    audioCount += count;
                    audioSize += bytes;
                }
                case "FILE" -> {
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
}
