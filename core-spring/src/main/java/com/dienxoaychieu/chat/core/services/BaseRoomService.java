package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("baseRoomService")
@RequiredArgsConstructor
public class BaseRoomService implements IBaseRoomService {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;

    // Tìm thực thể phòng chat theo ID (ném lỗi 404 nếu không tồn tại)
    @Override
    @Transactional(readOnly = true)
    public Room findEntityById(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng chat với ID: " + roomId));
    }

    // Lấy thông tin chi tiết thành viên đã được duyệt trong phòng (vai trò, trạng thái tắt tiếng)
    @Override
    @Transactional(readOnly = true)
    public RoomDetail findMemberDetail(Long roomId, Long userId) {
        return roomDetailRepository.findByRoomIdAndUserIdAndStatus(roomId, userId, MemberStatusEnum.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin thành viên trong phòng này."));
    }

    // Kiểm tra người dùng có phải thành viên hợp lệ (APPROVED) của phòng không (ném lỗi 403 nếu không có quyền)
    @Override
    @Transactional(readOnly = true)
    public void validateMemberInRoom(Long roomId, Long userId) {
        if (!roomDetailRepository.existsByRoomIdAndUserIdAndStatus(roomId, userId, MemberStatusEnum.APPROVED)) {
            throw new ForbiddenException("Bạn không có quyền truy cập phòng chat này.");
        }
    }

    // Cập nhật trạng thái khóa hoặc mở khóa phòng chat kèm lý do
    @Override
    @Transactional
    public void setRoomLock(Room room, boolean locked, String reason) {
        room.setLocked(locked);
        room.setLockReason(locked ? reason : null);
        roomRepository.save(room);
    }
}
