package com.dienxoaychieu.chat.modules.user.mappers;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RoomMapper {

    private final ModelMapper modelMapper;

    public Room toRoomEntity(RoomCreateRequest request) {
        Room room = modelMapper.map(request, Room.class);
        room.setId(null);
        return room;
    }

    public RoomMemberResponse toRoomMemberResponse(RoomDetail detail) {
        RoomMemberResponse response = modelMapper.map(detail, RoomMemberResponse.class);

        User member = detail.getUser();
        if (member != null) {
            response.setName(member.getName());
            response.setPhone(member.getPhone());
            response.setUserId(member.getId());
            response.setUsername(member.getUsername());
            response.setAvatar(member.getAvatar());
        }

        return response;
    }

    public RoomResponse toRoomResponse(
            Room room,
            List<RoomDetail> details,
            Long currentUserId,
            Long unreadCount,
            MessageResponse lastMessage
    ) {
        RoomResponse response = modelMapper.map(room, RoomResponse.class);
        response.setLastReadMessageId(null);
        response.setUnreadCount(unreadCount != null ? unreadCount : 0L);
        response.setLastMessage(lastMessage);

        if (details != null && !details.isEmpty()) {
            List<RoomMemberResponse> memberResponses = details.stream()
                    .map(this::toRoomMemberResponse)
                    .toList();
            response.setMembers(memberResponses);

            if (currentUserId != null) {
                details.stream()
                        .filter(d -> d.getUser() != null && d.getUser().getId().equals(currentUserId))
                        .findFirst()
                        .ifPresent(currentDetail -> {
                            response.setLastReadMessageId(currentDetail.getLastReadMessageId());
                            response.setIsMuted(currentDetail.getIsMuted());
                            response.setMutedUntil(currentDetail.getMutedUntil());
                        });
            }

            if (room.getType() == RoomTypeEnum.PRIVATE && currentUserId != null) {
                details.stream()
                        .filter(d -> d.getUser() != null && !d.getUser().getId().equals(currentUserId))
                        .findFirst()
                        .ifPresent(otherMember -> {
                            String displayName = (otherMember.getNickname() != null && !otherMember.getNickname().isBlank())
                                    ? otherMember.getNickname()
                                    : otherMember.getUser().getName();
                            response.setName(displayName);
                            response.setAvatarUrl(otherMember.getUser().getAvatar());
                        });
            }
        } else {
            response.setMembers(Collections.emptyList());
        }

        return response;
    }

    public RoomResponse toRoomResponse(
            Room room,
            List<RoomDetail> details,
            Long currentUserId,
            Long unreadCount
    ) {
        return toRoomResponse(room, details, currentUserId, unreadCount, null);
    }

    public RoomResponse toRoomResponse(Room room, List<RoomDetail> details, Long currentUserId) {
        return toRoomResponse(room, details, currentUserId, 0L, null);
    }

    public RoomResponse toRoomResponse(Room room, Long currentUserId) {
        return toRoomResponse(room, room.getRoomDetails(), currentUserId, 0L, null);
    }

    public Page<RoomResponse> toRoomResponsePage(
            Page<Room> roomPage,
            Long currentUserId,
            Map<Long, Long> unreadCountMap,
            Map<Long, MessageResponse> lastMessageMap
    ) {
        return roomPage.map(room -> toRoomResponse(
                room,
                room.getRoomDetails(),
                currentUserId,
                unreadCountMap.getOrDefault(room.getId(), 0L),
                lastMessageMap != null ? lastMessageMap.get(room.getLastMessageId()) : null
        ));
    }

    public Page<RoomResponse> toRoomResponsePage(
            Page<Room> roomPage,
            Long currentUserId,
            Map<Long, Long> unreadCountMap
    ) {
        return toRoomResponsePage(roomPage, currentUserId, unreadCountMap, Collections.emptyMap());
    }

    public Page<RoomResponse> toRoomResponsePage(Page<Room> roomPage, Long currentUserId) {
        return toRoomResponsePage(roomPage, currentUserId, Collections.emptyMap(), Collections.emptyMap());
    }
}
