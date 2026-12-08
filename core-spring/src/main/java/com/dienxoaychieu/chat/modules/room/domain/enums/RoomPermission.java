package com.dienxoaychieu.chat.modules.room.domain.enums;

// Quyền hạn trong phòng chat (sẵn sàng mở rộng vai trò mới như CREATOR mà không sửa logic validator)
public enum RoomPermission {
    MANAGE_SETTINGS,
    MANAGE_MEMBERS,
    MANAGE_ROLES,
    APPROVE_MEMBERS,
    MUTE_MEMBERS,
    PIN_MESSAGES,
    DELETE_ANY_MESSAGE
}
