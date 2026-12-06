package com.dienxoaychieu.chat.modules.user.services.auth;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IVerification;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ResetPasswordRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý gửi OTP và thiết lập mật khẩu lần đầu cho tài khoản đang đăng nhập
@Service
@RequiredArgsConstructor
public class AuthPasswordService {

    private final BaseUserService baseUserService;
    private final IVerification setPasswordVerificationService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Gửi mã OTP thiết lập mật khẩu lần đầu cho tài khoản đang đăng nhập
    @Transactional
    public void sendSetPasswordOtp(String username) {
        User user = baseUserService.findByUsername(username);
        setPasswordVerificationService.sendOtp(user);
    }

    // Xác thực OTP và thiết lập mật khẩu lần đầu
    @Transactional
    public void setPassword(String username, ResetPasswordRequest request) {
        if (!request.getPassword().equals(request.getConfirmed())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp.");
        }

        User user = baseUserService.findByUsername(username);
        setPasswordVerificationService.verifyOtp(user, request.getOtp());

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }
}
