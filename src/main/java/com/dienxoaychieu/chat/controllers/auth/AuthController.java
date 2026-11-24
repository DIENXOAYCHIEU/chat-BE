package com.dienxoaychieu.chat.controllers.auth;

import com.dienxoaychieu.chat.dtos.api.SuccessResponse;
import com.dienxoaychieu.chat.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.dtos.auth.RefreshTokenRequest;
import com.dienxoaychieu.chat.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.interfaces.IAuth;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuth authService;

    @PostMapping("/register")
    public ResponseEntity<SuccessResponse<LoginResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        LoginResponse result = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Đăng ký thành công", result));
    }

    @PostMapping("/login")
    public ResponseEntity<SuccessResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse result = authService.login(request);
        return ResponseEntity.ok(SuccessResponse.success("Đăng nhập thành công", result));
    }

    @PostMapping("/refresh")
    public ResponseEntity<SuccessResponse<LoginResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        LoginResponse result = authService.refreshToken(request);
        return ResponseEntity.ok(SuccessResponse.success("Làm mới token thành công", result));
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
        return ResponseEntity.ok(SuccessResponse.ok("Đăng xuất thành công"));
    }
}
