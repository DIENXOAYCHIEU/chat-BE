package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.modules.user.dtos.auth.AuthResult;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ResetPasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.VerifyEmailRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;

public interface IAuth {
    void register(RegisterRequest request);

    AuthResult verifyRegistrationEmail(VerifyEmailRequest request);

    void resendRegistrationOtp(ForgotPasswordRequest request);

    AuthResult login(LoginRequest request);

    AuthResult refreshToken(String refreshToken);

    UserDto me(String username);

    void logout(String username);

    void sendSetPasswordOtp(String username);

    void setPassword(String username, ResetPasswordRequest request);
}
