package com.dienxoaychieu.chat.core.interfaces;

import java.util.Collection;

public interface IBaseRealtimeService {

    // Gửi sự kiện realtime tới một người dùng cụ thể qua kênh đích (destination)
    void sendToUser(String username, String destination, String event, Object data);

    // Gửi sự kiện realtime tới danh sách nhiều người dùng qua kênh đích (destination)
    void sendToUsers(Collection<String> usernames, String destination, String event, Object data);

    // Phát sự kiện broadcast tới tất cả người dùng đang đăng ký kênh đích (destination)
    void broadcast(String destination, String event, Object data);
}
