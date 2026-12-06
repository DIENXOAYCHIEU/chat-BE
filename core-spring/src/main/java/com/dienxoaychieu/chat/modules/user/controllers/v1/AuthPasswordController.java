package com.dienxoaychieu.chat.modules.user.controllers.v1;

import com.dienxoaychieu.chat.core.dtos.SuccessResponse;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ResetPasswordRequest;
import com.dienxoaychieu.chat.modules.user.services.auth.AuthPasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Tiếp nhận API quên mật khẩu, đặt lại mật khẩu và thiết lập mật khẩu lần đầu
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthPasswordController {

    private final AuthPasswordService authPasswordService;

    @Qualifier("userForgotPasswordService")
    private final IUpdate<String, ForgotPasswordRequest> forgotPasswordService;

    @Qualifier("userResetPasswordService")
    private final IUpdate<String, ResetPasswordRequest> resetPasswordService;

    // Yêu cầu gửi mã OTP quên mật khẩu
    @PostMapping("/password/forgot")
    public ResponseEntity<SuccessResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        String message = forgotPasswordService.update(request);
        return ResponseEntity.ok(SuccessResponse.ok(message));
    }

    // Xác thực OTP và đặt lại mật khẩu mới
    @PostMapping("/password/reset")
    public ResponseEntity<SuccessResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        String message = resetPasswordService.update(request);
        return ResponseEntity.ok(SuccessResponse.ok(message));
    }

    // Yêu cầu gửi mã OTP thiết lập mật khẩu lần đầu (cho tài khoản đang đăng nhập)
    @PostMapping("/password/set/otp")
    public ResponseEntity<SuccessResponse<Void>> sendSetPasswordOtp(
            Authentication authentication
    ) {
        authPasswordService.sendSetPasswordOtp(authentication.getName());
        return ResponseEntity.ok(SuccessResponse.ok("Mã xác thực OTP đã được gửi tới email của bạn."));
    }

    // Xác thực OTP và thiết lập mật khẩu lần đầu
    @PostMapping("/password/set")
    public ResponseEntity<SuccessResponse<Void>> setPassword(
            Authentication authentication,
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authPasswordService.setPassword(authentication.getName(), request);
        return ResponseEntity.ok(SuccessResponse.ok("Thiết lập mật khẩu thành công."));
    }
}
