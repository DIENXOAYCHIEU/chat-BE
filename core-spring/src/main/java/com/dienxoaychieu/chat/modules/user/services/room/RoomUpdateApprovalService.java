package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateApprovalRequest;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomResponseHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Bật/tắt chế độ yêu cầu quản trị viên duyệt khi vào nhóm qua link mời
@Service("roomUpdateApprovalService")
@RequiredArgsConstructor
public class RoomUpdateApprovalService implements IUpdate<RoomResponse, RoomUpdateApprovalRequest> {

    private final RoomRepository roomRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomResponseHelper roomResponseHelper;
    private final RoomLockValidator roomLockValidator;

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
