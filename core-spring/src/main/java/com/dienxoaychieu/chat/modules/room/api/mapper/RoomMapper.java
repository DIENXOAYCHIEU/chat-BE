package com.dienxoaychieu.chat.modules.room.api.mapper;

import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi thực thể Room và RoomDetail sang RoomResponse/RoomMemberResponse
@Component
@RequiredArgsConstructor
public class RoomMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi RoomCreateRequest sang thực thể Room mới
    public Room toRoomEntity(RoomCreateRequest request) {
        Room room = modelMapper.map(request, Room.class);
        room.setId(null);
        room.setRequireApproval(request.getRequireApproval() == null || request.getRequireApproval());
        return room;
    }

    // Chuyển đổi chi tiết thành viên (RoomDetail) kèm thông tin User sang RoomMemberResponse
    public RoomMemberResponse toRoomMemberResponse(RoomDetail detail) {
        RoomMemberResponse response = modelMapper.map(detail, RoomMemberResponse.class);
        response.setStatus(detail.getStatus());
        response.setNotificationsMuted(detail.isNotificationsSilenced());
        response.setNotificationsMutedUntil(detail.getNotificationsMutedUntil());

        User member = detail.getUser();
        if (member != null) {
            response.setUserId(member.getId());
            response.setUsername(member.getUsername());
            response.setEmail(member.getEmail());
            response.setName(member.getName());
            response.setAvatar(member.getAvatar());
            response.setLastActiveAt(member.getLastActiveAt());
        }

        return response;
    }

    // Chuyển đổi thực thể Room đầy đủ thông tin (thành viên đã duyệt, tin nhắn cuối, số chưa đọc, trạng thái khóa) sang RoomResponse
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
        response.setIsLocked(room.isLocked());
        response.setLockReason(room.getLockReason());
        response.setRequireApproval(room.isRequireApproval());

        List<RoomDetail> approvedDetails = details == null
                ? Collections.emptyList()
                : details.stream()
                        .filter(d -> d.getStatus() == MemberStatusEnum.APPROVED)
                        .toList();

        if (!approvedDetails.isEmpty()) {
            List<RoomMemberResponse> memberResponses = approvedDetails.stream()
                    .map(this::toRoomMemberResponse)
                    .toList();
            response.setMembers(memberResponses);

            if (currentUserId != null) {
                approvedDetails.stream()
                        .filter(d -> d.getUser() != null && d.getUser().getId().equals(currentUserId))
                        .findFirst()
                        .ifPresent(currentDetail -> {
                            response.setLastReadMessageId(currentDetail.getLastReadMessageId());
                            response.setIsMuted(currentDetail.isMuted());
                            response.setMutedUntil(currentDetail.getMutedUntil());
                            response.setNotificationsMuted(currentDetail.isNotificationsSilenced());
                            response.setNotificationsMutedUntil(currentDetail.getNotificationsMutedUntil());
                        });
            }

            if (room.getType() == RoomTypeEnum.PRIVATE && currentUserId != null) {
                approvedDetails.stream()
                        .filter(d -> d.getUser() != null && !d.getUser().getId().equals(currentUserId))
                        .findFirst()
                        .ifPresent(otherMember -> {
                            response.setName(otherMember.getUser().getName());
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

    // Chuyển đổi danh sách phân trang Page<Room> sang Page<RoomResponse>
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
