package com.dienxoaychieu.chat.modules.auth.application.service;

import com.dienxoaychieu.chat.modules.auth.api.dto.request.ResetPasswordRequest;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý gửi OTP và thiết lập mật khẩu lần đầu cho tài khoản đang đăng nhập
@Service
@RequiredArgsConstructor
public class AuthPasswordService {

    private final UserQueryService baseUserService;
    private final VerificationService setPasswordVerificationService;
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
