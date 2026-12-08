package com.dienxoaychieu.chat.modules.audit.domain.enums;

import lombok.Getter;

@Getter
public enum AuditActionEnum {
    LOCK_USER("Khóa tài khoản người dùng"),
    UNLOCK_USER("Mở khóa tài khoản người dùng"),
    UPDATE_USER_ROLE("Cập nhật vai trò người dùng"),
    FORCE_LOGOUT_USER("Cưỡng chế đăng xuất người dùng"),
    DELETE_USER("Xóa mềm tài khoản người dùng"),
    RESTORE_USER("Khôi phục tài khoản người dùng"),
    DELETE_MESSAGE("Gỡ tin nhắn vi phạm"),
    LOCK_ROOM("Khóa phòng trò chuyện"),
    UNLOCK_ROOM("Mở khóa phòng trò chuyện"),
    RESOLVE_MODERATION_ALERT("Xử lý cảnh báo kiểm duyệt"),
    BROADCAST_NOTIFICATION("Phát thông báo hệ thống"),
    REVOKE_NOTIFICATION("Thu hồi thông báo hệ thống"),
    CREATE_BANNED_WORD("Thêm từ khóa cấm"),
    DELETE_BANNED_WORD("Xóa từ khóa cấm");

    private final String description;

    AuditActionEnum(String description) {
        this.description = description;
    }
}
