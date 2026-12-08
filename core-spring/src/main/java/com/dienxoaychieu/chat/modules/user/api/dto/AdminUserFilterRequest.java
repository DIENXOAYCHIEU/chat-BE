package com.dienxoaychieu.chat.modules.user.api.dto;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;

public record AdminUserFilterRequest(
        String keyword,
        RoleEnum role,
        Boolean isVerified,
        Boolean isLocked,
        Boolean isDeleted
) {}
