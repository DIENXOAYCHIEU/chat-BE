package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateIsMutedRequest;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.validators.RoomMemberValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khóa hoặc mở khóa quyền gửi tin nhắn (mute) của thành viên trong nhóm
@Service("roomUpdateIsMutedService")
@RequiredArgsConstructor
public class RoomUpdateIsMutedService implements IUpdate<RoomMemberResponse, RoomUpdateIsMutedRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService baseUserService;
    private final RoomMapper roomMapper;
    private final RoomMemberValidator roomMemberValidator;

    // Khóa hoặc mở khóa quyền nhắn tin của một thành viên trong nhóm chat (chỉ dành cho ADMIN phòng)
    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateIsMutedRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền khóa nhắn tin thành viên."
        );

        RoomDetail targetDetail = roomQueryService.findMemberDetail(room.getId(), request.getTargetUserId());
        roomMemberValidator.validateMuteMember(
                currentUser.getId(), targetDetail, request.getIsMuted(), request.getMutedUntil()
        );

        if (Boolean.TRUE.equals(request.getIsMuted())) {
            targetDetail.setMuted(true);
            targetDetail.setMutedUntil(request.getMutedUntil());
        } else {
            targetDetail.setMuted(false);
            targetDetail.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetDetail);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
