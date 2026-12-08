package com.dienxoaychieu.chat.modules.room.domain.enums;

import java.util.EnumSet;
import java.util.Set;
import lombok.Getter;

@Getter
public enum MemberRoleEnum {
    ADMIN("Quản trị viên nhóm", 50, EnumSet.allOf(RoomPermission.class)),
    MEMBER("Thành viên", 10, EnumSet.noneOf(RoomPermission.class)),
    ;

    private final String description;
    private final int hierarchyLevel;
    private final Set<RoomPermission> permissions;

    MemberRoleEnum(String description, int hierarchyLevel, Set<RoomPermission> permissions) {
        this.description = description;
        this.hierarchyLevel = hierarchyLevel;
        this.permissions = permissions;
    }

    public boolean hasPermission(RoomPermission permission) {
        return permissions.contains(permission);
    }

    public boolean canManageGroup() {
        return hasPermission(RoomPermission.MANAGE_SETTINGS);
    }

    public boolean outranks(MemberRoleEnum other) {
        return other != null && this.hierarchyLevel > other.hierarchyLevel;
    }

    public boolean isProtectedFrom(MemberRoleEnum actorRole) {
        return actorRole == null || this.hierarchyLevel >= actorRole.hierarchyLevel;
    }
}
