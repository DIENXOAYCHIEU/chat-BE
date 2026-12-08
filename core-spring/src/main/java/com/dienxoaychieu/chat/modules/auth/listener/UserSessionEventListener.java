package com.dienxoaychieu.chat.modules.auth.listener;

import com.dienxoaychieu.chat.modules.auth.application.UserSessionControlService;
import com.dienxoaychieu.chat.modules.user.event.UserLockedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Lắng nghe UserLockedEvent để tự động đưa Access Token vào blacklist và ngắt kết nối WebSocket
@Component
@RequiredArgsConstructor
public class UserSessionEventListener {

    private final UserSessionControlService userSessionControlService;

    @EventListener
    public void onUserLocked(UserLockedEvent event) {
        userSessionControlService.blacklistAndForceDisconnect(
                event.userId(),
                event.username(),
                event.reason()
        );
    }
}
