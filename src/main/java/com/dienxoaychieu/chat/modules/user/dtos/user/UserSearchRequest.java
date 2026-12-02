package com.dienxoaychieu.chat.modules.user.dtos.user;

import org.springframework.data.domain.Pageable;

public record UserSearchRequest(
    String keyword,
    Pageable pageable
) {}
