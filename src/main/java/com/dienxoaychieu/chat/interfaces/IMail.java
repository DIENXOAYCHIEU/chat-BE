package com.dienxoaychieu.chat.interfaces;

public interface IMail {
    String generateOtp();

    void sendOtpEmail(String toEmail, String otp, long expirationMinutes);
}
