package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateIsMutedRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Khóa hoặc mở khóa quyền gửi tin nhắn (mute) của thành viên trong nhóm
@Service("roomUpdateIsMutedService")
@RequiredArgsConstructor
public class RoomUpdateIsMutedService implements UpdateUseCase<RoomMemberResponse, RoomUpdateIsMutedRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService baseUserService;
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
