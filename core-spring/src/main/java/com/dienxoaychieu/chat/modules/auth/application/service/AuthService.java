package com.dienxoaychieu.chat.modules.auth.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.modules.auth.api.mapper.AuthMapper;
import com.dienxoaychieu.chat.modules.auth.api.dto.response.AuthResult;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.LoginRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.response.LoginResponse;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.RegisterRequest;
import com.dienxoaychieu.chat.modules.auth.api.dto.request.VerifyEmailRequest;
import com.dienxoaychieu.chat.modules.user.api.mapper.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.common.exception.InvalidCredentialsException;
import com.dienxoaychieu.chat.infrastructure.security.JwtService;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý nghiệp vụ đăng ký, xác thực OTP, đăng nhập, cấp token và phiên người dùng
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;

    @Qualifier("userCreateService")
    private final CreateUseCase<User, RegisterRequest> userCreateService;

    private final VerificationService registerVerificationService;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // Đăng ký tài khoản mới và gửi mã OTP xác thực email
    @Transactional
    public void register(RegisterRequest request) {
        User user = userCreateService.create(request);
        registerVerificationService.sendOtp(user);
    }

    // Xác thực OTP email sau khi đăng ký, kích hoạt tài khoản và cấp token đăng nhập
    @Transactional
    public AuthResult verifyRegistrationEmail(VerifyEmailRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        if (user.isVerified()) {
            throw new BadRequestException("Tài khoản này đã được xác thực email trước đó.");
        }

        registerVerificationService.verifyOtp(user, request.getOtp());
        user.setVerified(true);
        return issueTokensAndSave(user);
    }

    // Gửi lại mã OTP xác thực email đăng ký
    @Transactional
    public void resendRegistrationOtp(ForgotPasswordRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        if (user.isVerified()) {
            throw new BadRequestException("Tài khoản này đã được xác thực email trước đó.");
        }

        registerVerificationService.sendOtp(user);
    }

    // Đăng nhập bằng email và mật khẩu
    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Email hoặc mật khẩu không chính xác");
        }

        if (!user.isVerified()) {
            throw new ForbiddenException("Tài khoản chưa được xác thực email. Vui lòng kiểm tra hộp thư để kích hoạt.");
        }

        userAccountStateService.validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

    // Cấp lại Access Token và xoay vòng Refresh Token mới
    @Transactional
    public AuthResult refreshToken(String token) {
        if (token == null || token.isBlank() || !jwtService.isValid(token)) {
            throw new InvalidCredentialsException("Refresh token không hợp lệ hoặc đã hết hạn");
        }

        String username = jwtService.extractUsername(token);
        User user = baseUserService.findByUsername(username);

        if (user.getRefreshToken() == null || !user.getRefreshToken().equals(token)) {
            throw new InvalidCredentialsException("Refresh token đã bị thu hồi");
        }

        if (user.getRefreshTokenExpiry() != null && user.getRefreshTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidCredentialsException("Refresh token đã hết hạn");
        }

        userAccountStateService.validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

    // Đăng xuất và thu hồi Refresh Token hiện tại
    @Transactional
    public void logout(String username) {
        User user = baseUserService.findByUsername(username);
        userAccountStateService.revokeRefreshToken(user);
    }

    // Lấy thông tin hồ sơ người dùng đang đăng nhập
    @Transactional(readOnly = true)
    public UserDto me(String username) {
        User user = baseUserService.findByUsername(username);
        return userMapper.toUserDto(user);
    }

    // Sinh cặp Access Token & Refresh Token mới, cập nhật thời gian hoạt động và lưu DB
    private AuthResult issueTokensAndSave(User user) {
        String accessToken = jwtService.generateToken(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());

        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(
                LocalDateTime.now().plus(jwtService.getRefreshExpiration())
        );
        user.setLastActiveAt(LocalDateTime.now());
        userRepository.save(user);

        LoginResponse response = authMapper.toLoginResponse(accessToken, user);
        return new AuthResult(response, refreshToken);
    }
}
