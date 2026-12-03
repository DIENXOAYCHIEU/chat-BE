package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IVerification;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ForgotPasswordRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userForgotPasswordService")
@RequiredArgsConstructor
public class UserForgotPasswordService implements IUpdate<String, ForgotPasswordRequest> {

    private final IBaseUserService baseUserService;
    private final IVerification passwordResetVerificationService;

    // Tìm người dùng theo email, kiểm tra trạng thái khóa và gửi mã OTP đặt lại mật khẩu
    @Override
    @Transactional
    public String update(ForgotPasswordRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        baseUserService.validateAndAutoUnlockIfExpired(user);

        passwordResetVerificationService.sendOtp(user);

        return "Đã gửi mã OTP đặt lại mật khẩu qua email";
    }
}
