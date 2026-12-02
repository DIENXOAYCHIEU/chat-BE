package com.dienxoaychieu.chat.modules.user.services.auth;

import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.InvalidCredentialsException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.auth.AuthResult;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.modules.user.dtos.auth.RegisterRequest;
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

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AuthResult register(RegisterRequest request) {
        User user = userCreateService.create(request);
        return issueTokensAndSave(user);
    }

    @Override
    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = baseUserService.findByEmail(request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Email hoặc mật khẩu không chính xác");
        }

        baseUserService.validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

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

    @Override
    @Transactional
    public void logout(String username) {
        User user = baseUserService.findByUsername(username);
        baseUserService.revokeRefreshToken(user);
        userRepository.save(user);
    }

    @Override
    public UserDto me(String username) {
        User user = baseUserService.findByUsername(username);
        return userMapper.toUserDto(user);
    }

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