package com.dienxoaychieu.chat.modules.room.api.mapper;

import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomDetailResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

// Chuyển đổi thông tin phòng chat và thành viên sang DTO quản trị
@Component
@RequiredArgsConstructor
public class AdminRoomMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi Room sang AdminRoomResponse kèm tổng số thành viên
    public AdminRoomResponse toAdminRoomResponse(Room room, long memberCount) {
        if (room == null) {
            return null;
        }
        AdminRoomResponse response = modelMapper.map(room, AdminRoomResponse.class);
        response.setLocked(room.isLocked());
        response.setRequireApproval(room.isRequireApproval());
        response.setMemberCount(memberCount);
        return response;
    }

    // Chuyển đổi RoomDetail sang AdminRoomMemberResponse phục vụ màn hình chi tiết phòng của Admin
    public AdminRoomMemberResponse toAdminRoomMemberResponse(RoomDetail detail) {
        if (detail == null) {
            return null;
        }
        User user = detail.getUser();
        return AdminRoomMemberResponse.builder()
                .userId(user != null ? user.getId() : null)
                .username(user != null ? user.getUsername() : null)
                .name(user != null ? user.getName() : null)
                .email(user != null ? user.getEmail() : null)
                .avatar(user != null ? user.getAvatar() : null)
                .role(detail.getRole())
                .status(detail.getStatus())
                .isMuted(detail.isMuted())
                .mutedUntil(detail.getMutedUntil())
                .joinedAt(detail.getJoinedAt())
                .build();
    }

    public AdminRoomDetailResponse toAdminRoomDetailResponse(
            Room room,
            List<RoomDetail> members,
            long totalMessages,
            long pendingAlertsCount
    ) {
        List<AdminRoomMemberResponse> memberResponses = members.stream()
                .map(this::toAdminRoomMemberResponse)
                .toList();
        return AdminRoomDetailResponse.builder()
                .room(toAdminRoomResponse(room, memberResponses.size()))
                .totalMessages(totalMessages)
                .pendingAlertsCount(pendingAlertsCount)
                .members(memberResponses)
                .build();
    }
}
