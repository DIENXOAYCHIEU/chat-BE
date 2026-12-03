package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.common.enums.VerificationTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.IMail;
import com.dienxoaychieu.chat.core.repositories.VerificationTokenRepository;
import java.security.SecureRandom;
import org.springframework.stereotype.Service;

@Service
public class SetPasswordVerificationService extends AbstractVerificationService {

    public SetPasswordVerificationService(
            VerificationTokenRepository tokenRepository,
            IMail mailService,
            SecureRandom secureRandom) {
        super(tokenRepository, mailService, secureRandom);
    }

    @Override
    public VerificationTypeEnum getSupportedType() {
        return VerificationTypeEnum.SET_PASSWORD;
    }

    @Override
    protected long getExpirationMinutes() {
        return 5;
    }

    @Override
    protected String buildEmailSubject() {
        return "Mã xác thực OTP thiết lập mật khẩu lần đầu";
    }

    @Override
    protected String buildEmailBody(String otp, long expirationMinutes) {
        return "Xin chào,\n\n" +
                "Mã OTP để thiết lập mật khẩu lần đầu cho tài khoản của bạn là: " + otp + "\n" +
                "Mã này sẽ hết hạn sau " + expirationMinutes + " phút.\n\n" +
                "Vui lòng không chia sẻ mã này cho bất kỳ ai.";
    }
}
