package com.dienxoaychieu.chat.modules.auth.api.dto;

public record AuthResult(
    LoginResponse loginResponse,
    String refreshToken
) {}
