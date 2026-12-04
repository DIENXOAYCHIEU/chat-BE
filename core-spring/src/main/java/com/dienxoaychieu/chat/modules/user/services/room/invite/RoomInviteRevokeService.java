package com.dienxoaychieu.chat.modules.user.services.room.invite;

import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomInviteRevokeRequest;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomMemberManagementHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomInviteRevokeService")
@RequiredArgsConstructor
public class RoomInviteRevokeService implements IDelete<Void, RoomInviteRevokeRequest> {

    private final RoomInviteRepository roomInviteRepository;
    private final IBaseRoomService baseRoomService;
    private final IBaseUserService baseUserService;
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
