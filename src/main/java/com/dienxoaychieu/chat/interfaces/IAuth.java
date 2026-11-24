package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.auth.AuthResult;
import com.dienxoaychieu.chat.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.dtos.user.UserDto;

public interface IAuth {
    AuthResult register(RegisterRequest request);
    AuthResult login(LoginRequest request);
    AuthResult refreshToken(String refreshToken);
    UserDto me(String username);
    void logout(String username);
}
