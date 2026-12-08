package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.room.api.dto.request.AdminRoomLockRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khóa hoặc mở khóa phòng chat từ trang quản trị và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminRoomLockService implements UpdateUseCase<Void, AdminRoomLockRequest> {

    private final RoomQueryService roomQueryService;
    private final RoomRepository roomRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Khóa hoặc mở khóa phòng trò chuyện và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public Void update(AdminRoomLockRequest request) {
        Room room = roomQueryService.findEntityById(request.getRoomId());
        boolean lock = Boolean.TRUE.equals(request.getIsLocked());
        setRoomLock(room, lock, request.getReason());

        eventPublisher.publishEvent(new AuditLogEvent(lock ? "LOCK_ROOM" : "UNLOCK_ROOM",
                "ROOM",
                room.getId(),
                request.getReason(),
                "roomName=" + room.getName()
        ));
        return null;
    }
    @Transactional
    public void setRoomLock(Room room, boolean locked, String reason) {
        room.setLocked(locked);
        room.setLockReason(locked ? reason : null);
        roomRepository.save(room);
    }
}
