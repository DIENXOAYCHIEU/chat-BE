package com.dienxoaychieu.chat.modules.room.broker;

import com.dienxoaychieu.chat.modules.room.domain.Room;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.RoomRepository;
import com.dienxoaychieu.chat.shared.realtime.broker.BrokerConstants;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

// Đồng bộ cache danh sách thành viên phòng chat trên Redis phục vụ Go Realtime Gateway
@Service
@RequiredArgsConstructor
@Slf4j
public class RoomMemberCacheService {

    private final StringRedisTemplate stringRedisTemplate;
    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;

    public void syncRoomMembers(Long roomId) {
        if (roomId == null) {
            return;
        }
        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        writeRoomMembers(roomId, details);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUpRoomMembersCache() {
        try {
            List<Long> roomIds = roomRepository.findAll().stream()
                    .map(Room::getId)
                    .toList();
            if (roomIds.isEmpty()) {
                return;
            }

            Map<Long, List<RoomDetail>> detailsByRoomId = roomDetailRepository.findAllByRoomIdsWithUser(roomIds)
                    .stream()
                    .collect(Collectors.groupingBy(detail -> detail.getRoom().getId()));

            roomIds.forEach(roomId ->
                    writeRoomMembers(roomId, detailsByRoomId.getOrDefault(roomId, Collections.emptyList()))
            );
            log.info("Đã đồng bộ cache thành viên của {} phòng lên Redis", roomIds.size());
        } catch (Exception ex) {
            log.warn("Không thể đồng bộ cache thành viên phòng lên Redis lúc khởi động: {}", ex.getMessage());
        }
    }

    private void writeRoomMembers(Long roomId, List<RoomDetail> details) {
        String key = BrokerConstants.ROOM_MEMBERS_KEY_PREFIX + roomId;
        stringRedisTemplate.delete(key);
        if (!details.isEmpty()) {
            String[] usernames = details.stream()
                    .map(d -> d.getUser().getUsername())
                    .toArray(String[]::new);
            stringRedisTemplate.opsForSet().add(key, usernames);
        }
    }
}
