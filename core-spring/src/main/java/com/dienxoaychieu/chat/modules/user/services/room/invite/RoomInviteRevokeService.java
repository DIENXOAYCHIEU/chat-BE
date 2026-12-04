package com.dienxoaychieu.chat.modules.user.services.room.invite;

import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteRevokeRequest;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thu hồi link mời tham gia nhóm
@Service("roomInviteRevokeService")
@RequiredArgsConstructor
public class RoomInviteRevokeService implements IDelete<Void, RoomInviteRevokeRequest> {

    private final RoomInviteRepository roomInviteRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final RoomMemberManagementHelper memberManagementHelper;

    // Thu hồi (vô hiệu hóa) một link mời hiện có của phòng chat nhóm (chỉ ADMIN)
    @Override
    @Transactional
    public Void delete(RoomInviteRevokeRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        memberManagementHelper.validateGroupAdmin(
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
