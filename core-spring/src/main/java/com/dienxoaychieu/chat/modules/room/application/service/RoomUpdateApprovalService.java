package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateApprovalRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomLockValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomResponseHelper;

// Bật/tắt chế độ yêu cầu quản trị viên duyệt khi vào nhóm qua link mời
@Service("roomUpdateApprovalService")
@RequiredArgsConstructor
public class RoomUpdateApprovalService implements UpdateUseCase<RoomResponse, RoomUpdateApprovalRequest> {

    private final RoomRepository roomRepository;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
    private final RoomMemberValidator roomMemberValidator;
    private final RoomResponseHelper roomResponseHelper;
    private final RoomLockValidator roomLockValidator;

    // Bật hoặc tắt chế độ duyệt thành viên khi tham gia nhóm qua link mời (chỉ ADMIN)
    @Override
    @Transactional
    public RoomResponse update(RoomUpdateApprovalRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomLockValidator.validate(room);
        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền thay đổi cài đặt duyệt thành viên."
        );

        room.setRequireApproval(Boolean.TRUE.equals(request.getRequireApproval()));
        Room savedRoom = roomRepository.save(room);

        return roomResponseHelper.toRoomResponse(savedRoom, currentUser.getId());
    }
}
