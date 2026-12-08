package com.dienxoaychieu.chat.modules.user.domain.enums;

// Danh mục quyền nghiệp vụ mức hệ thống (giúp mở rộng vai trò mới như CREATOR theo nguyên tắc OCP)
public enum AppPermission {
    ADMIN_PANEL_ACCESS,
    USER_MANAGE,
    USER_ROLE_MANAGE,
    ROOM_MODERATE,
    MODERATION_MANAGE,
    NOTIFICATION_BROADCAST,
    AUDIT_VIEW,
    DASHBOARD_VIEW,
    CREATOR_STUDIO_ACCESS
}
