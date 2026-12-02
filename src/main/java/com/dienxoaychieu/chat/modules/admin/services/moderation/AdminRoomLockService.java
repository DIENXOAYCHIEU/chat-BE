package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.AdminRoomLockRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminRoomLockService implements IUpdate<Void, AdminRoomLockRequest> {

    private final IBaseRoomService baseRoomService;

    @Override
    @Transactional
    public Void update(AdminRoomLockRequest request) {
        Room room = baseRoomService.findEntityById(request.getRoomId());
        boolean lock = Boolean.TRUE.equals(request.getIsLocked());
        baseRoomService.setRoomLock(room, lock, request.getReason());
        return null;
    }
}