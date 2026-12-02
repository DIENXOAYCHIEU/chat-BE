package com.dienxoaychieu.chat.modules.user.controllers.rest;

import com.dienxoaychieu.chat.config.AppProperties;
import com.dienxoaychieu.chat.common.dtos.SuccessResponse;
import com.dienxoaychieu.chat.modules.user.dtos.auth.*;
import com.dienxoaychieu.chat.modules.user.dtos.user.*;
import com.dienxoaychieu.chat.modules.user.interfaces.IAuth;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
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

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final IAuth authService;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    @Qualifier("userForgotPasswordService")
    private final IUpdate<String, ForgotPasswordRequest> forgotPasswordService;

    @Qualifier("userResetPasswordService")
    private final IUpdate<String, ResetPasswordRequest> resetPasswordService;

    private static final String REFRESH_COOKIE_NAME = "refreshToken";

    @PostMapping("/register")
    public ResponseEntity<SuccessResponse<LoginResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        AuthResult result = authService.register(request);
        ResponseCookie cookie = buildRefreshCookie(
                result.refreshToken(),
                jwtService.getRefreshExpiration().toSeconds()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(SuccessResponse.created("Đăng ký thành công", result.loginResponse()));
    }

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

    @GetMapping("/me")
    public ResponseEntity<SuccessResponse<UserDto>> me(
            Authentication authentication
    ) {
        UserDto result = authService.me(authentication.getName());
        return ResponseEntity.ok(SuccessResponse.success(result));
    }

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

    @PostMapping("/password/forgot")
    public ResponseEntity<SuccessResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        String message = forgotPasswordService.update(request);
        return ResponseEntity.ok(SuccessResponse.ok(message));
    }

    @PostMapping("/password/reset")
    public ResponseEntity<SuccessResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        String message = resetPasswordService.update(request);
        return ResponseEntity.ok(SuccessResponse.ok(message));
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
