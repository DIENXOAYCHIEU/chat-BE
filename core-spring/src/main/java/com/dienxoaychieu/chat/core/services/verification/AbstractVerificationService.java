package com.dienxoaychieu.chat.core.services.verification;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.entities.VerificationToken;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IVerification;
import com.dienxoaychieu.chat.core.repositories.VerificationTokenRepository;
import com.dienxoaychieu.chat.core.services.mail.MailService;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public abstract class AbstractVerificationService implements IVerification {

    protected final VerificationTokenRepository tokenRepository;
    protected final MailService mailService;
    protected final SecureRandom secureRandom;

    private static final long RESEND_COOLDOWN_SECONDS = 60;

    protected abstract long getExpirationMinutes();

    protected abstract String buildEmailSubject();

    protected abstract String buildEmailBody(String otp, long expirationMinutes);

    // Sinh mã OTP, kiểm tra chống spam 60s, lưu DB và gửi email
    @Override
    @Transactional
    public void sendOtp(User user) {
        long expirationMinutes = getExpirationMinutes();
        LocalDateTime now = LocalDateTime.now();

        VerificationToken token = tokenRepository
                .findByUserAndType(user, getSupportedType())
                .map(existing -> {
                    LocalDateTime lastSentTime = existing.getExpiryDate().minusMinutes(expirationMinutes);
                    if (lastSentTime.plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(now)) {
                        throw new BadRequestException("Vui lòng đợi 60 giây trước khi yêu cầu gửi lại mã OTP.");
                    }
                    return existing;
                })
                .orElseGet(() -> VerificationToken.builder()
                        .user(user)
                        .type(getSupportedType())
                        .build());

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        token.setToken(otp);
        token.setExpiryDate(now.plusMinutes(expirationMinutes));

        tokenRepository.save(token);
        mailService.sendEmail(user.getEmail(), buildEmailSubject(), buildEmailBody(otp, expirationMinutes));
    }

    // Xác thực mã OTP và xóa token sau khi dùng thành công
    @Override
    @Transactional
    public void verifyOtp(User user, String otp) {
        VerificationToken token = tokenRepository
                .findByUserAndType(user, getSupportedType())
                .orElseThrow(() -> new BadRequestException("Không tìm thấy mã xác thực hợp lệ."));

        if (token.isExpired()) {
            throw new BadRequestException("Mã xác thực OTP đã hết hạn.");
        }

        if (!token.getToken().equals(otp)) {
            throw new BadRequestException("Mã xác thực OTP không chính xác.");
        }

        tokenRepository.delete(token);
    }
}
