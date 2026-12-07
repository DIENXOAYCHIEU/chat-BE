package com.dienxoaychieu.chat.shared.realtime.broker;

// Cổng phân giải và mở khóa tự động người dùng khi xử lý sự kiện inbound (SOLID DIP)
public interface InboundUserResolverPort {
    InboundUserContext resolveActiveUser(String username);
}
