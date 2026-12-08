package com.dienxoaychieu.chat.modules.user.api.dto.request;

import org.springframework.data.domain.Pageable;

public record UserSearchRequest(
    String keyword,
    Pageable pageable
) {}
