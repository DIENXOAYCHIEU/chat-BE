package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.realtime.RealtimeEventPublisher;
import com.dienxoaychieu.chat.core.realtime.RealtimePayload;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("baseRealtimeService")
@RequiredArgsConstructor
public class BaseRealtimeService implements IBaseRealtimeService {

    private final RealtimeEventPublisher eventPublisher;

    @Override
    public void sendToUser(String username, String destination, String event, Object data) {
        if (username == null || username.isBlank()) {
            return;
        }
        eventPublisher.sendToUser(username, destination, RealtimePayload.of(event, data));
    }

    @Override
    public void sendToUsers(Collection<String> usernames, String destination, String event, Object data) {
        if (usernames == null || usernames.isEmpty()) {
            return;
        }
        eventPublisher.sendToUsers(usernames, destination, RealtimePayload.of(event, data));
    }

    @Override
    public void broadcast(String destination, String event, Object data) {
        eventPublisher.broadcast(destination, RealtimePayload.of(event, data));
    }
}
