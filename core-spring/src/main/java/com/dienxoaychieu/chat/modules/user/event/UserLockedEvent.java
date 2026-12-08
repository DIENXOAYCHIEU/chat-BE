package com.dienxoaychieu.chat.modules.user.event;

// Sự kiện phát sinh khi tài khoản bị khóa hoặc xóa mềm để tự động thu hồi phiên & ngắt socket
public record UserLockedEvent(Long userId, String username, String reason) {
}
