package com.dienxoaychieu.chat.modules.auth.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý yêu cầu quên mật khẩu và gửi OTP qua email
@Service("userForgotPasswordService")
@RequiredArgsConstructor
public class UserForgotPasswordService implements UpdateUseCase<String, ForgotPasswordRequest> {

    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;
    private final VerificationService passwordResetVerificationService;

    // Tìm người dùng theo email, kiểm tra trạng thái khóa và gửi mã OTP đặt lại mật khẩu
    @Override
    @Transactional
    public String update(ForgotPasswordRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        userAccountStateService.validateAndAutoUnlockIfExpired(user);

        passwordResetVerificationService.sendOtp(user);

        return "Đã gửi mã OTP đặt lại mật khẩu qua email";
    }
}
