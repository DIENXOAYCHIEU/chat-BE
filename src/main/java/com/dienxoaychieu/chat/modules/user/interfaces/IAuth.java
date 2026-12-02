package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.modules.user.dtos.auth.AuthResult;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;

public interface IAuth {
    AuthResult register(RegisterRequest request);
    AuthResult login(LoginRequest request);
    AuthResult refreshToken(String refreshToken);
    UserDto me(String username);
    void logout(String username);
}
