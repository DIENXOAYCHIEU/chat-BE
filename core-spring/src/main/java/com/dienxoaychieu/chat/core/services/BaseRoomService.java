package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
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

    @Override
    public Room findEntityById(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng chat với ID: " + roomId));
    }

    @Override
    public RoomDetail findMemberDetail(Long roomId, Long userId) {
        return roomDetailRepository.findByRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin thành viên trong phòng này."));
    }

    @Override
    public void validateMemberInRoom(Long roomId, Long userId) {
        if (!roomDetailRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BadRequestException("Bạn không có quyền truy cập phòng chat này.");
        }
    }

    @Override
    @Transactional
    public void setRoomLock(Room room, boolean locked, String reason) {
        room.setLocked(locked);
        room.setLockReason(locked ? reason : null);
        roomRepository.save(room);
    }
}
