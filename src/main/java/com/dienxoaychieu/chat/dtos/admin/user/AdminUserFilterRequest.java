package com.dienxoaychieu.chat.dtos.admin.user;

import com.dienxoaychieu.chat.common.enums.RoleEnum;

public record AdminUserFilterRequest(
        String keyword,
        RoleEnum role,
        Boolean isLocked,
        Boolean isDeleted
) {}