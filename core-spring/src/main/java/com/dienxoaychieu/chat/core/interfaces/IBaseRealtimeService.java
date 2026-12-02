package com.dienxoaychieu.chat.core.interfaces;

import java.util.Collection;

public interface IBaseRealtimeService {

    void sendToUser(String username, String destination, String event, Object data);

    void sendToUsers(Collection<String> usernames, String destination, String event, Object data);

    void broadcast(String destination, String event, Object data);
}
