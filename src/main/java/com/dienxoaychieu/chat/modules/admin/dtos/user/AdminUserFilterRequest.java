package com.dienxoaychieu.chat.modules.admin.dtos.user;

import com.dienxoaychieu.chat.common.enums.RoleEnum;

public record AdminUserFilterRequest(
        String keyword,
        RoleEnum role,
        Boolean isLocked,
        Boolean isDeleted
) {}