package com.dienxoaychieu.chat.services.admin.moderation;

import com.dienxoaychieu.chat.dtos.admin.moderation.AdminRoomLockRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminRoomLockService implements IUpdate<Void, AdminRoomLockRequest> {

    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public Void update(AdminRoomLockRequest request) {
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng trò chuyện"));

        boolean lock = Boolean.TRUE.equals(request.getIsLocked());
        room.setLocked(lock);
        room.setLockReason(lock ? request.getReason() : null);
        roomRepository.save(room);
        return null;
    }
}