package com.dienxoaychieu.chat.core.services.verification;

import com.dienxoaychieu.chat.core.enums.VerificationTypeEnum;
import com.dienxoaychieu.chat.core.repositories.VerificationTokenRepository;
import com.dienxoaychieu.chat.core.services.mail.MailService;
import java.security.SecureRandom;
import org.springframework.stereotype.Service;

// Dịch vụ gửi và xác thực OTP khi đăng ký tài khoản
@Service
public class RegisterVerificationService extends AbstractVerificationService {

    public RegisterVerificationService(
            VerificationTokenRepository tokenRepository,
            MailService mailService,
            SecureRandom secureRandom) {
        super(tokenRepository, mailService, secureRandom);
    }

    @Override
    public VerificationTypeEnum getSupportedType() {
        return VerificationTypeEnum.EMAIL_VERIFICATION;
    }

    @Override
    protected long getExpirationMinutes() {
        return 10;
    }

    @Override
    protected String buildEmailSubject() {
        return "Mã xác thực OTP đăng ký tài khoản";
    }

    @Override
    protected String buildEmailBody(String otp, long expirationMinutes) {
        return "Xin chào,\n\n" +
                "Cảm ơn bạn đã đăng ký tài khoản. Mã OTP xác thực email của bạn là: " + otp + "\n" +
                "Mã này sẽ hết hạn sau " + expirationMinutes + " phút.\n\n" +
                "Vui lòng không chia sẻ mã này cho bất kỳ ai.";
    }
}
