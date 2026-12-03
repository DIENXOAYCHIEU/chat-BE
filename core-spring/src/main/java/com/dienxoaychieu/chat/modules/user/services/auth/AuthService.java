package com.dienxoaychieu.chat.modules.user.services.auth;

import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.exceptions.InvalidCredentialsException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IVerification;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.auth.AuthResult;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ForgotPasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.modules.user.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.ResetPasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.VerifyEmailRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.interfaces.IAuth;
import com.dienxoaychieu.chat.modules.user.mappers.AuthMapper;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
import com.dienxoaychieu.chat.security.JwtService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuth {

    private final IBaseUserService baseUserService;

    @Qualifier("userCreateService")
    private final ICreate<User, RegisterRequest> userCreateService;

    private final IVerification registerVerificationService;
    private final IVerification setPasswordVerificationService;

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // Đăng ký tài khoản mới và gửi mã OTP xác thực email
    @Override
    @Transactional
    public void register(RegisterRequest request) {
        User user = userCreateService.create(request);
        registerVerificationService.sendOtp(user);
    }

    // Xác thực OTP email sau khi đăng ký, kích hoạt tài khoản và cấp token đăng nhập
    @Override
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
    @Override
    @Transactional
    public void resendRegistrationOtp(ForgotPasswordRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        if (user.isVerified()) {
            throw new BadRequestException("Tài khoản này đã được xác thực email trước đó.");
        }

        registerVerificationService.sendOtp(user);
    }

    // Đăng nhập bằng email và mật khẩu
    @Override
    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Email hoặc mật khẩu không chính xác");
        }

        if (!user.isVerified()) {
            throw new ForbiddenException("Tài khoản chưa được xác thực email. Vui lòng kiểm tra hộp thư để kích hoạt.");
        }

        baseUserService.validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

    // Cấp lại Access Token và xoay vòng Refresh Token mới
    @Override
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

        baseUserService.validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

    // Đăng xuất và thu hồi Refresh Token hiện tại
    @Override
    @Transactional
    public void logout(String username) {
        User user = baseUserService.findByUsername(username);
        baseUserService.revokeRefreshToken(user);
    }

    // Lấy thông tin hồ sơ người dùng đang đăng nhập
    @Override
    @Transactional(readOnly = true)
    public UserDto me(String username) {
        User user = baseUserService.findByUsername(username);
        return userMapper.toUserDto(user);
    }

    // Gửi mã OTP thiết lập mật khẩu lần đầu cho tài khoản đang đăng nhập
    @Override
    @Transactional
    public void sendSetPasswordOtp(String username) {
        User user = baseUserService.findByUsername(username);
        setPasswordVerificationService.sendOtp(user);
    }

    // Xác thực OTP và thiết lập mật khẩu lần đầu
    @Override
    @Transactional
    public void setPassword(String username, ResetPasswordRequest request) {
        if (!request.getPassword().equals(request.getConfirmed())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp.");
        }

        User user = baseUserService.findByUsername(username);
        setPasswordVerificationService.verifyOtp(user, request.getOtp());

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    // Sinh cặp Access Token & Refresh Token mới, cập nhật thời gian hoạt động và lưu DB
    private AuthResult issueTokensAndSave(User user) {
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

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
