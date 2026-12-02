package com.dienxoaychieu.chat.modules.user.services.room.helper;

import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class RoomResponseHelper {

    private final RoomDetailRepository roomDetailRepository;
    private final IQueryMessage messageQueryService;
    private final RoomMapper roomMapper;

    public RoomResponseHelper(
            RoomDetailRepository roomDetailRepository,
            @Lazy IQueryMessage messageQueryService,
            RoomMapper roomMapper
    ) {
        this.roomDetailRepository = roomDetailRepository;
        this.messageQueryService = messageQueryService;
        this.roomMapper = roomMapper;
    }

    public RoomResponse toRoomResponse(Room room, Long currentUserId) {
        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        Map<Long, Long> unreadMap = messageQueryService.getUnreadCountMapByRoomIds(
                List.of(room.getId()), currentUserId
        );

        return roomMapper.toRoomResponse(
                room,
                details,
                currentUserId,
                unreadMap.getOrDefault(room.getId(), 0L),
                findLastMessage(room)
        );
    }

    public Page<RoomResponse> toRoomResponsePage(Page<Room> roomPage, Long currentUserId) {
        List<Room> roomsWithMessages = roomPage.getContent().stream()
                .filter(room -> room.getLastMessageId() != null)
                .toList();

        List<Long> roomIds = roomsWithMessages.stream()
                .map(Room::getId)
                .toList();
        List<Long> lastMessageIds = roomsWithMessages.stream()
                .map(Room::getLastMessageId)
                .filter(Objects::nonNull)
                .toList();

        Map<Long, Long> unreadCountMap = messageQueryService.getUnreadCountMapByRoomIds(roomIds, currentUserId);
        Map<Long, MessageResponse> lastMessageMap = messageQueryService.getMessageResponseMapByIds(lastMessageIds);

        return roomMapper.toRoomResponsePage(roomPage, currentUserId, unreadCountMap, lastMessageMap);
    }

    private MessageResponse findLastMessage(Room room) {
        if (room.getLastMessageId() == null) {
            return null;
        }

        return messageQueryService.getMessageResponseMapByIds(List.of(room.getLastMessageId()))
                .get(room.getLastMessageId());
    }
}
