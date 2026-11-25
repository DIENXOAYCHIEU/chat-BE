package com.dienxoaychieu.chat.mappers;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomCreateRequest;
import com.dienxoaychieu.chat.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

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
            response.setUserId(member.getId());
            response.setUsername(member.getUsername());
            response.setAvatar(member.getAvatar());
        }

        return response;
    }

    public RoomResponse toRoomResponse(Room room, List<RoomDetail> details, Long currentUserId) {
        RoomResponse response = modelMapper.map(room, RoomResponse.class);

        if (details != null && !details.isEmpty()) {
            List<RoomMemberResponse> memberResponses = details.stream()
                    .map(this::toRoomMemberResponse)
                    .toList();
            response.setMembers(memberResponses);

            if (room.getType() == RoomTypeEnum.PRIVATE && currentUserId != null) {
                details.stream()
                        .filter(d -> d.getUser() != null && !d.getUser().getId().equals(currentUserId))
                        .findFirst()
                        .ifPresent(otherMember -> {
                            String displayName = (otherMember.getNickname() != null && !otherMember.getNickname().isBlank())
                                    ? otherMember.getNickname()
                                    : otherMember.getUser().getUsername();
                            response.setName(displayName);
                            response.setAvatarUrl(otherMember.getUser().getAvatar());
                        });
            }
        } else {
            response.setMembers(Collections.emptyList());
        }

        return response;
    }

    public RoomResponse toRoomResponse(Room room, Long currentUserId) {
        return toRoomResponse(room, room.getRoomDetails(), currentUserId);
    }

    public Page<RoomResponse> toRoomResponsePage(Page<Room> roomPage, Long currentUserId) {
        return roomPage.map(room -> toRoomResponse(room, currentUserId));
    }
}
