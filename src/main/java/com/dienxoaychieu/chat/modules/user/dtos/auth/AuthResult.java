package com.dienxoaychieu.chat.modules.user.dtos.auth;

public record AuthResult(
    LoginResponse loginResponse,
    String refreshToken
) {}
