package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.common.enums.VerificationTypeEnum;
import com.dienxoaychieu.chat.core.entities.User;

public interface IVerification {
    VerificationTypeEnum getSupportedType();

    void sendOtp(User user);

    void verifyOtp(User user, String otp);
}
