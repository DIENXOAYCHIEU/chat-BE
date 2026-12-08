package com.dienxoaychieu.chat.modules.room.api.mapper;

import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInvitePreviewResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomInvite;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

// Chuyển đổi thực thể RoomInvite sang DTO phản hồi và xem trước
@Component
@RequiredArgsConstructor
public class RoomInviteMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi thực thể RoomInvite sang DTO thông tin mã mời chi tiết bằng ModelMapper
    public RoomInviteResponse toRoomInviteResponse(RoomInvite invite) {
        if (invite == null) {
            return null;
        }

        RoomInviteResponse response = modelMapper.map(invite, RoomInviteResponse.class);
        response.setRoomId(invite.getRoom() != null ? invite.getRoom().getId() : null);
        response.setValid(invite.isValid());

        User creator = invite.getCreatedBy();
        if (creator != null) {
            response.setCreatedById(creator.getId());
            response.setCreatedByName(creator.getName());
        }

        return response;
    }

    // Chuyển đổi thực thể RoomInvite sang DTO xem trước thông tin phòng bằng ModelMapper
    public RoomInvitePreviewResponse toRoomInvitePreviewResponse(
            RoomInvite invite,
            long memberCount,
            MemberStatusEnum currentUserStatus
    ) {
        if (invite == null) {
            return null;
        }

        Room room = invite.getRoom();
        RoomInvitePreviewResponse response = room != null
                ? modelMapper.map(room, RoomInvitePreviewResponse.class)
                : new RoomInvitePreviewResponse();

        response.setCode(invite.getCode());
        if (room != null) {
            response.setRoomId(room.getId());
            response.setRoomName(room.getName());
            response.setAvatarUrl(room.getAvatarUrl());
            response.setRequireApproval(room.isRequireApproval());
        }
        response.setMemberCount(memberCount);
        response.setCurrentUserStatus(currentUserStatus);
        return response;
    }
}
