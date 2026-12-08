package com.dienxoaychieu.chat.modules.auth.application.service;

import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.auth.domain.enums.VerificationTypeEnum;

public interface VerificationService {
    VerificationTypeEnum getSupportedType();

    void sendOtp(User user);

    void verifyOtp(User user, String otp);
}
