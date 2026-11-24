package com.dienxoaychieu.chat.dtos.auth;

public record AuthResult(
    LoginResponse loginResponse,
    String refreshToken
) {}
