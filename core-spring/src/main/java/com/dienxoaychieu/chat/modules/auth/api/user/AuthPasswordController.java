package com.dienxoaychieu.chat.modules.auth.api.user;

import com.dienxoaychieu.chat.modules.auth.api.dto.request.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.ResetPasswordRequest;
import com.dienxoaychieu.chat.modules.auth.application.service.AuthPasswordService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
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
    private final UpdateUseCase<String, ForgotPasswordRequest> forgotPasswordService;

    @Qualifier("userResetPasswordService")
    private final UpdateUseCase<String, ResetPasswordRequest> resetPasswordService;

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
