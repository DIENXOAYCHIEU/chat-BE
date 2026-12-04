package com.dienxoaychieu.chat.modules.user.services.auth;

import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IVerification;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ResetPasswordRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xác thực OTP và đặt lại mật khẩu mới cho người dùng
@Service("userResetPasswordService")
@RequiredArgsConstructor
public class UserResetPasswordService implements IUpdate<String, ResetPasswordRequest> {

    private final BaseUserService baseUserService;
    private final IVerification passwordResetVerificationService;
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
        baseUserService.revokeRefreshToken(user);
        userRepository.save(user);

        return "Đặt lại mật khẩu thành công";
    }
}
