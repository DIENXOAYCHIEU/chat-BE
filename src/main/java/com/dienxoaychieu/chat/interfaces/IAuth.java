package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.dtos.auth.RefreshTokenRequest;
import com.dienxoaychieu.chat.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.dtos.user.UserDto;

public interface IAuth {
    LoginResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    LoginResponse refreshToken(RefreshTokenRequest request);
    UserDto me(String username);
    void logout(String username);
}
