package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomInviteRevokeRequest;
import com.dienxoaychieu.chat.modules.room.domain.Room;
import com.dienxoaychieu.chat.modules.room.domain.RoomInvite;
import com.dienxoaychieu.chat.modules.room.domain.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.exceptions.BadRequestException;
import com.dienxoaychieu.chat.shared.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.shared.web.interfaces.IDelete;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thu hồi link mời tham gia nhóm
@Service("roomInviteRevokeService")
@RequiredArgsConstructor
public class RoomInviteRevokeService implements IDelete<Void, RoomInviteRevokeRequest> {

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
