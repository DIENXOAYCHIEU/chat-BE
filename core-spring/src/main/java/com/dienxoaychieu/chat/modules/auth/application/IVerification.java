package com.dienxoaychieu.chat.modules.auth.application;

import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.mail.VerificationTypeEnum;

public interface IVerification {
    VerificationTypeEnum getSupportedType();

    void sendOtp(User user);

    void verifyOtp(User user, String otp);
}
