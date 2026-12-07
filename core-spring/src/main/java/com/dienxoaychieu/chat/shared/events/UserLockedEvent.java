package com.dienxoaychieu.chat.shared.events;

// Sự kiện phát sinh khi tài khoản bị khóa hoặc xóa mềm để tự động thu hồi phiên & ngắt socket
public record UserLockedEvent(Long userId, String username, String reason) {
}
