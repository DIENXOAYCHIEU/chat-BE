package com.dienxoaychieu.chat.modules.room.listener;

import com.dienxoaychieu.chat.modules.room.application.port.RoomMemberCachePort;
import com.dienxoaychieu.chat.modules.room.event.RoomMembersChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Lắng nghe thay đổi thành viên phòng và chỉ đồng bộ Redis sau khi transaction DB đã commit
@Component
@RequiredArgsConstructor
public class RoomMemberCacheListener {

    private final RoomMemberCachePort roomMemberCachePort;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRoomMembersChanged(RoomMembersChangedEvent event) {
        if (event != null && event.roomId() != null) {
            roomMemberCachePort.syncRoomMembers(event.roomId());
        }
    }
}
