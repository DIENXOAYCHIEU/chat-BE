package com.dienxoaychieu.chat.modules.auth.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.ResetPasswordRequest;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xác thực OTP và đặt lại mật khẩu mới cho người dùng
@Service("userResetPasswordService")
@RequiredArgsConstructor
public class UserResetPasswordService implements UpdateUseCase<String, ResetPasswordRequest> {

    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;
    private final VerificationService passwordResetVerificationService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Xác thực OTP quên mật khẩu, cập nhật mật khẩu mới và thu hồi phiên đăng nhập cũ
    @Override
    @Transactional
    public String update(ResetPasswordRequest request) {
        if (!request.getPassword().equals(request.getConfirmed())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }

        User user = baseUserService.findByEmail(request.getEmail());
        passwordResetVerificationService.verifyOtp(user, request.getOtp());

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userAccountStateService.revokeRefreshToken(user);
        userRepository.save(user);

        return "Đặt lại mật khẩu thành công";
    }
}
