package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateApprovalRequest;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomResponseHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomUpdateApprovalService")
@RequiredArgsConstructor
public class RoomUpdateApprovalService implements IUpdate<RoomResponse, RoomUpdateApprovalRequest> {

    private final RoomRepository roomRepository;
    private final IBaseRoomService baseRoomService;
    private final IBaseUserService baseUserService;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomResponseHelper roomResponseHelper;

    @Qualifier("roomLockValidator")
    private final IValidate<Room> roomLockValidator;

    // Bật hoặc tắt chế độ duyệt thành viên khi tham gia nhóm qua link mời (chỉ ADMIN)
    @Override
    @Transactional
    public RoomResponse update(RoomUpdateApprovalRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomLockValidator.validate(room);
        memberManagementHelper.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền thay đổi cài đặt duyệt thành viên."
        );

        room.setRequireApproval(Boolean.TRUE.equals(request.getRequireApproval()));
        Room savedRoom = roomRepository.save(room);

        return roomResponseHelper.toRoomResponse(savedRoom, currentUser.getId());
    }
}
