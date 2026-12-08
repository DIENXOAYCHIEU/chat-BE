package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomInviteRevokeRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomInvite;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Thu hồi link mời tham gia nhóm
@Service("roomInviteRevokeService")
@RequiredArgsConstructor
public class RoomInviteRevokeService implements DeleteUseCase<Void, RoomInviteRevokeRequest> {

    private final RoomInviteRepository roomInviteRepository;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
    private final RoomMemberValidator roomMemberValidator;

    // Thu hồi (vô hiệu hóa) một link mời hiện có của phòng chat nhóm (chỉ ADMIN)
    @Override
    @Transactional
    public Void delete(RoomInviteRevokeRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền thu hồi link mời."
        );

        RoomInvite invite = roomInviteRepository.findByIdAndRoomId(request.getInviteId(), room.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã mời trong phòng này."));

        if (!invite.isActive()) {
            throw new BadRequestException("Link mời này đã bị thu hồi trước đó.");
        }

        invite.setActive(false);
        roomInviteRepository.save(invite);
        return null;
    }
}
