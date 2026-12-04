package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Hủy yêu cầu tham gia nhóm đang chờ duyệt của người dùng
@Service("roomCancelJoinRequestService")
@RequiredArgsConstructor
public class RoomCancelJoinRequestService implements IDelete<Void, Long> {

    private final RoomDetailRepository roomDetailRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;

    // Hủy yêu cầu tham gia nhóm đang ở trạng thái chờ duyệt của chính người dùng hiện tại
    @Override
    @Transactional
    public Void delete(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        baseRoomService.findEntityById(roomId);

        RoomDetail pendingDetail = roomDetailRepository
                .findByRoomIdAndUserIdAndStatus(roomId, currentUser.getId(), MemberStatusEnum.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu tham gia đang chờ duyệt."));

        roomDetailRepository.delete(pendingDetail);
        return null;
    }
}
