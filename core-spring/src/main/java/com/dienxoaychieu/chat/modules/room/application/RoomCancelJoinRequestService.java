package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.domain.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.shared.web.interfaces.IDelete;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Hủy yêu cầu tham gia nhóm đang chờ duyệt của người dùng
@Service("roomCancelJoinRequestService")
@RequiredArgsConstructor
public class RoomCancelJoinRequestService implements IDelete<Void, Long> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;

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
