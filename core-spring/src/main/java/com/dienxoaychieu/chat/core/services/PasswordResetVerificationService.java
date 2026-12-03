package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.common.enums.VerificationTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.IMail;
import com.dienxoaychieu.chat.core.repositories.VerificationTokenRepository;
import java.security.SecureRandom;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetVerificationService extends AbstractVerificationService {

    public PasswordResetVerificationService(
            VerificationTokenRepository tokenRepository,
            IMail mailService,
            SecureRandom secureRandom) {
        super(tokenRepository, mailService, secureRandom);
    }

    @Override
    public VerificationTypeEnum getSupportedType() {
        return VerificationTypeEnum.PASSWORD_RESET;
    }

    @Override
    protected long getExpirationMinutes() {
        return 5;
    }

    @Override
    protected String buildEmailSubject() {
        return "Mã xác thực OTP đặt lại mật khẩu";
    }

    @Override
    protected String buildEmailBody(String otp, long expirationMinutes) {
        return "Xin chào,\n\n" +
                "Mã OTP để đặt lại mật khẩu của bạn là: " + otp + "\n" +
                "Mã này sẽ hết hạn sau " + expirationMinutes + " phút.\n\n" +
                "Vui lòng không chia sẻ mã này cho bất kỳ ai.";
    }
}
