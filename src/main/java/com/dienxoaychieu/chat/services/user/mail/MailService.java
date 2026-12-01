package com.dienxoaychieu.chat.services.user.mail;

import com.dienxoaychieu.chat.interfaces.IMail;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class MailService implements IMail {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Override
    public String generateOtp() {
        int number = SECURE_RANDOM.nextInt(1_000_000);
        return String.format("%06d", number);
    }

    @Override
    @Async
    public void sendOtpEmail(String toEmail, String otp, long expirationMinutes) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Mã xác thực OTP đặt lại mật khẩu");
        message.setText(
                "Xin chào,\n\n" +
                "Mã OTP để đặt lại mật khẩu của bạn là: " + otp + "\n" +
                "Mã này sẽ hết hạn sau " + expirationMinutes + " phút.\n\n" +
                "Vui lòng không chia sẻ mã này cho bất kỳ ai."
        );

        mailSender.send(message);
    }
}
