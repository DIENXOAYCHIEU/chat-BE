package com.dienxoaychieu.chat.modules.auth.api.user;

import com.dienxoaychieu.chat.modules.auth.api.dto.response.AuthResult;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.LoginRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.response.LoginResponse;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.RegisterRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.VerifyEmailRequest;
import com.dienxoaychieu.chat.modules.auth.application.service.AuthService;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import com.dienxoaychieu.chat.infrastructure.properties.JwtProperties;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Tiếp nhận API đăng ký, xác thực tài khoản, đăng nhập, làm mới token và phiên hiện tại
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "refreshToken";

    private final AuthService authService;
    private final JwtProperties jwtProperties;
    private final AppProperties appProperties;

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
                jwtProperties.getRefreshExpiration().toSeconds()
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
                jwtProperties.getRefreshExpiration().toSeconds()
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
                jwtProperties.getRefreshExpiration().toSeconds()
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
