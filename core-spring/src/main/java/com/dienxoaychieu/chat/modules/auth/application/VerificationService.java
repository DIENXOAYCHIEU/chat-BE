package com.dienxoaychieu.chat.modules.auth.application;

import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.modules.auth.domain.enums.VerificationTypeEnum;

public interface VerificationService {
    VerificationTypeEnum getSupportedType();

    void sendOtp(User user);

    void verifyOtp(User user, String otp);
}
