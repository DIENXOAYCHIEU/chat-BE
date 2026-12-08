package com.dienxoaychieu.chat.modules.auth.listener;

import com.dienxoaychieu.chat.modules.auth.application.service.UserSessionControlService;
import com.dienxoaychieu.chat.modules.user.event.UserLockedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Lắng nghe UserLockedEvent sau khi transaction DB commit thành công để thu hồi token và ngắt WebSocket
@Component
@RequiredArgsConstructor
public class UserSessionEventListener {

    private final UserSessionControlService userSessionControlService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onUserLocked(UserLockedEvent event) {
        userSessionControlService.blacklistAndForceDisconnect(
                event.userId(),
                event.username(),
                event.reason()
        );
    }
}
