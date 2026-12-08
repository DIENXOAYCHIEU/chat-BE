package com.dienxoaychieu.chat.modules.auth.api.dto.response;

public record AuthResult(
    LoginResponse loginResponse,
    String refreshToken
) {}
