package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.AdminRoomLockRequest;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khóa hoặc mở khóa phòng chat từ trang quản trị và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminRoomLockService implements IUpdate<Void, AdminRoomLockRequest> {

    private final BaseRoomService baseRoomService;
    private final AdminAuditLogService adminAuditLogService;

    // Khóa hoặc mở khóa phòng trò chuyện và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public Void update(AdminRoomLockRequest request) {
        Room room = baseRoomService.findEntityById(request.getRoomId());
        boolean lock = Boolean.TRUE.equals(request.getIsLocked());
        baseRoomService.setRoomLock(room, lock, request.getReason());

        adminAuditLogService.record(
                lock ? AuditActionEnum.LOCK_ROOM : AuditActionEnum.UNLOCK_ROOM,
                "ROOM",
                room.getId(),
                request.getReason(),
                "roomName=" + room.getName()
        );
        return null;
    }
}
