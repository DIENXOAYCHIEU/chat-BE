package com.dienxoaychieu.chat.core.broker.room;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import java.util.List;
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
        String key = BrokerConstants.ROOM_MEMBERS_KEY_PREFIX + roomId;
        stringRedisTemplate.delete(key);
        if (!details.isEmpty()) {
            String[] usernames = details.stream()
                    .map(d -> d.getUser().getUsername())
                    .toArray(String[]::new);
            stringRedisTemplate.opsForSet().add(key, usernames);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUpRoomMembersCache() {
        try {
            List<Room> rooms = roomRepository.findAll();
            for (Room room : rooms) {
                syncRoomMembers(room.getId());
            }
            log.info("Đã đồng bộ cache thành viên của {} phòng lên Redis", rooms.size());
        } catch (Exception ex) {
            log.warn("Không thể đồng bộ cache thành viên phòng lên Redis lúc khởi động: {}", ex.getMessage());
        }
    }
}
