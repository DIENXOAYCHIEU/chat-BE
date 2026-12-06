package com.dienxoaychieu.chat.modules.user.helpers.room;

import com.dienxoaychieu.chat.core.broker.presence.PresenceSnapshot;
import com.dienxoaychieu.chat.core.broker.presence.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageSummaryHelper;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Bổ sung số tin chưa đọc và tin nhắn cuối khi dựng RoomResponse
@Component
@RequiredArgsConstructor
public class RoomResponseHelper {

    private final RoomDetailRepository roomDetailRepository;
    private final MessageSummaryHelper messageSummaryHelper;
    private final RoomMapper roomMapper;
    private final RedisPresenceService redisPresenceService;

    // Chuyển đổi Room sang RoomResponse kèm thành viên, số tin nhắn chưa đọc và trạng thái online
    public RoomResponse toRoomResponse(Room room, Long currentUserId) {
        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        Map<Long, Long> unreadMap = messageSummaryHelper.getUnreadCountMapByRoomIds(
                List.of(room.getId()), currentUserId
        );

        RoomResponse response = roomMapper.toRoomResponse(
                room,
                details,
                currentUserId,
                unreadMap.getOrDefault(room.getId(), 0L),
                findLastMessage(room)
        );
        enrichMembersPresence(response.getMembers());
        return response;
    }

    // Chuyển đổi Page<Room> sang Page<RoomResponse> theo lô (tránh N+1 query cho thành viên, unreadCount và presence)
    public Page<RoomResponse> toRoomResponsePage(Page<Room> roomPage, Long currentUserId) {
        List<Room> rooms = roomPage.getContent();
        if (rooms.isEmpty()) {
            return Page.empty(roomPage.getPageable());
        }

        List<Long> allRoomIds = rooms.stream()
                .map(Room::getId)
                .toList();

        List<Long> lastMessageIds = rooms.stream()
                .map(Room::getLastMessageId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Long, List<RoomDetail>> detailsByRoomId = roomDetailRepository.findAllByRoomIdsWithUser(allRoomIds)
                .stream()
                .collect(Collectors.groupingBy(d -> d.getRoom().getId()));

        Map<Long, Long> unreadCountMap = messageSummaryHelper.getUnreadCountMapByRoomIds(allRoomIds, currentUserId);
        Map<Long, MessageResponse> lastMessageMap = messageSummaryHelper.getMessageResponseMapByIds(lastMessageIds);

        Page<RoomResponse> resultPage = roomPage.map(room -> roomMapper.toRoomResponse(
                room,
                detailsByRoomId.getOrDefault(room.getId(), Collections.emptyList()),
                currentUserId,
                unreadCountMap.getOrDefault(room.getId(), 0L),
                room.getLastMessageId() != null ? lastMessageMap.get(room.getLastMessageId()) : null
        ));

        List<RoomMemberResponse> allMembers = resultPage.getContent().stream()
                .flatMap(r -> r.getMembers().stream())
                .toList();
        enrichMembersPresence(allMembers);

        return resultPage;
    }

    // Cập nhật trạng thái online / lastSeen từ Redis cho danh sách thành viên phòng
    public void enrichMembersPresence(Collection<RoomMemberResponse> members) {
        if (members == null || members.isEmpty()) {
            return;
        }
        List<String> usernames = members.stream()
                .map(RoomMemberResponse::getUsername)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<String, PresenceSnapshot> presenceMap = redisPresenceService.getPresenceMap(usernames);
        for (RoomMemberResponse member : members) {
            PresenceSnapshot snapshot = presenceMap.get(member.getUsername());
            if (snapshot != null) {
                member.setIsOnline(snapshot.online());
                if (snapshot.lastSeen() != null) {
                    member.setLastActiveAt(snapshot.lastSeen());
                }
            } else {
                member.setIsOnline(false);
            }
        }
    }

    private MessageResponse findLastMessage(Room room) {
        if (room.getLastMessageId() == null) {
            return null;
        }

        return messageSummaryHelper.getMessageResponseMapByIds(List.of(room.getLastMessageId()))
                .get(room.getLastMessageId());
    }
}
