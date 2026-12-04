package com.dienxoaychieu.chat.modules.user.controllers.v1;

import com.dienxoaychieu.chat.core.dtos.SuccessResponse;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.config.AppProperties;
import com.dienxoaychieu.chat.modules.user.dtos.auth.*;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.services.auth.AuthService;
import com.dienxoaychieu.chat.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API xác thực tài khoản, đăng nhập, làm mới token và mật khẩu
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    @Qualifier("userForgotPasswordService")
    private final IUpdate<String, ForgotPasswordRequest> forgotPasswordService;

    @Qualifier("userResetPasswordService")
    private final IUpdate<String, ResetPasswordRequest> resetPasswordService;

    private static final String REFRESH_COOKIE_NAME = "refreshToken";

    // Đăng ký tài khoản mới và gửi mã OTP xác thực qua email
    @PostMapping("/register")
    public ResponseEntity<SuccessResponse<Void>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.ok("Đăng ký thành công. Vui lòng kiểm tra email để nhập mã xác thực OTP."));
    }

    // Xác thực OTP email sau khi đăng ký, kích hoạt tài khoản và cấp token đăng nhập
    @PostMapping("/verify-email")
    public ResponseEntity<SuccessResponse<LoginResponse>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request
    ) {
        AuthResult result = authService.verifyRegistrationEmail(request);
        ResponseCookie cookie = buildRefreshCookie(
                result.refreshToken(),
                jwtService.getRefreshExpiration().toSeconds()
        );

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(SuccessResponse.success("Xác thực email thành công", result.loginResponse()));
    }

    // Gửi lại mã OTP xác thực email đăng ký
    @PostMapping("/resend-verification")
    public ResponseEntity<SuccessResponse<Void>> resendVerification(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        authService.resendRegistrationOtp(request);
        return ResponseEntity.ok(SuccessResponse.ok("Đã gửi lại mã xác thực OTP tới email của bạn."));
    }

    // Đăng nhập bằng email và mật khẩu
    @PostMapping("/login")
    public ResponseEntity<SuccessResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        AuthResult result = authService.login(request);
        ResponseCookie cookie = buildRefreshCookie(
                result.refreshToken(),
                jwtService.getRefreshExpiration().toSeconds()
        );

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(SuccessResponse.success("Đăng nhập thành công", result.loginResponse()));
    }

    // Cấp lại Access Token và xoay vòng Refresh Token mới từ HttpOnly Cookie
    @PostMapping("/refresh")
    public ResponseEntity<SuccessResponse<LoginResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken
    ) {
        AuthResult result = authService.refreshToken(refreshToken);
        ResponseCookie cookie = buildRefreshCookie(
                result.refreshToken(),
                jwtService.getRefreshExpiration().toSeconds()
        );

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(SuccessResponse.success("Làm mới token thành công", result.loginResponse()));
    }

    // Lấy thông tin hồ sơ người dùng đang đăng nhập
    @GetMapping("/me")
    public ResponseEntity<SuccessResponse<UserDto>> me(
            Authentication authentication
    ) {
        UserDto result = authService.me(authentication.getName());
        return ResponseEntity.ok(SuccessResponse.success(result));
    }

    // Đăng xuất và xóa HttpOnly Cookie chứa Refresh Token
    @PostMapping("/logout")
    public ResponseEntity<SuccessResponse<Void>> logout(
            Authentication authentication
    ) {
        authService.logout(authentication.getName());
        ResponseCookie cleanCookie = buildRefreshCookie("", 0);

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body(SuccessResponse.ok("Đăng xuất thành công"));
    }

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
        authService.sendSetPasswordOtp(authentication.getName());
        return ResponseEntity.ok(SuccessResponse.ok("Mã xác thực OTP đã được gửi tới email của bạn."));
    }

    // Xác thực OTP và thiết lập mật khẩu lần đầu
    @PostMapping("/password/set")
    public ResponseEntity<SuccessResponse<Void>> setPassword(
            Authentication authentication,
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.setPassword(authentication.getName(), request);
        return ResponseEntity.ok(SuccessResponse.ok("Thiết lập mật khẩu thành công."));
    }

    private ResponseCookie buildRefreshCookie(String token, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(appProperties.isCookieSecure())
                .path("/api/v1/auth")
                .maxAge(maxAgeSeconds)
                .sameSite(appProperties.getCookieSameSite())
                .build();
    }
}
