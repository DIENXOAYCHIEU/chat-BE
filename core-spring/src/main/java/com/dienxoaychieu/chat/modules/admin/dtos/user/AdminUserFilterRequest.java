package com.dienxoaychieu.chat.modules.admin.dtos.user;

import com.dienxoaychieu.chat.core.enums.RoleEnum;

public record AdminUserFilterRequest(
        String keyword,
        RoleEnum role,
        Boolean isVerified,
        Boolean isLocked,
        Boolean isDeleted
) {}
