package com.dienxoaychieu.chat.modules.user.domain.enums;

import com.dienxoaychieu.chat.modules.user.domain.enums.AppPermission;
import java.util.EnumSet;
import java.util.Set;
import lombok.Getter;

@Getter
public enum RoleEnum {
    DEV("Nhà phát triển", EnumSet.allOf(AppPermission.class)),
    ADMIN("Quản trị viên", EnumSet.of(
            AppPermission.ADMIN_PANEL_ACCESS,
            AppPermission.USER_MANAGE,
            AppPermission.ROOM_MODERATE,
            AppPermission.MODERATION_MANAGE,
            AppPermission.NOTIFICATION_BROADCAST,
            AppPermission.AUDIT_VIEW,
            AppPermission.DASHBOARD_VIEW
    )),
    USER("Người dùng", EnumSet.noneOf(AppPermission.class)),
    ;

    private final String description;
    private final Set<AppPermission> permissions;

    RoleEnum(String description, Set<AppPermission> permissions) {
        this.description = description;
        this.permissions = permissions;
    }

    public boolean hasPermission(AppPermission permission) {
        return permissions.contains(permission);
    }

    public boolean canAccessAdminPanel() {
        return hasPermission(AppPermission.ADMIN_PANEL_ACCESS);
    }
}
