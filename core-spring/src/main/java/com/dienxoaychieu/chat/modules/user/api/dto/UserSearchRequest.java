package com.dienxoaychieu.chat.modules.user.api.dto;

import org.springframework.data.domain.Pageable;

public record UserSearchRequest(
    String keyword,
    Pageable pageable
) {}
