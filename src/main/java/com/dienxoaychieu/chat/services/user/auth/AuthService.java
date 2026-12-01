package com.dienxoaychieu.chat.services.user.auth;

import com.dienxoaychieu.chat.dtos.auth.AuthResult;
import com.dienxoaychieu.chat.dtos.auth.LoginRequest;
import com.dienxoaychieu.chat.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.exceptions.InvalidCredentialsException;
import com.dienxoaychieu.chat.interfaces.IAuth;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.AuthMapper;
import com.dienxoaychieu.chat.mappers.user.UserMapper;
import com.dienxoaychieu.chat.repositories.UserRepository;
import com.dienxoaychieu.chat.security.JwtService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuth {

    private final IQueryUser userQueryService;

    @Qualifier("userCreateService")
    private final ICreate<User, RegisterRequest> userCreateService;

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private static final DateTimeFormatter LOCK_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    @Override
    @Transactional
    public AuthResult register(RegisterRequest request) {
        User user = userCreateService.create(request);
        return issueTokensAndSave(user);
    }

    @Override
    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = userQueryService.findByEmail(request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Email hoặc mật khẩu không chính xác");
        }

        validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

    @Override
    @Transactional
    public AuthResult refreshToken(String token) {
        if (token == null || token.isBlank() || !jwtService.isValid(token)) {
            throw new InvalidCredentialsException("Refresh token không hợp lệ hoặc đã hết hạn");
        }

        String username = jwtService.extractUsername(token);
        User user = userQueryService.findByUsername(username);

        if (user.getRefreshToken() == null || !user.getRefreshToken().equals(token)) {
            throw new InvalidCredentialsException("Refresh token đã bị thu hồi");
        }

        if (user.getRefreshTokenExpiry() != null && user.getRefreshTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidCredentialsException("Refresh token đã hết hạn");
        }

        validateAndAutoUnlockIfExpired(user);
        return issueTokensAndSave(user);
    }

    @Override
    @Transactional
    public void logout(String username) {
        User user = userQueryService.findByUsername(username);
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        userRepository.save(user);
    }

    @Override
    public UserDto me(String username) {
        User user = userQueryService.findByUsername(username);
        return userMapper.toUserDto(user);
    }

    private void validateAndAutoUnlockIfExpired(User user) {
        if (!user.isLocked()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        // Nếu đã hết thời hạn khóa tạm thời -> tự động mở khóa
        if (user.getLockedUntil() != null && user.getLockedUntil().isBefore(now)) {
            user.setLocked(false);
            user.setLockedUntil(null);
            user.setLockReason(null);
            userRepository.save(user);
            return;
        }

        String reason = (user.getLockReason() != null && !user.getLockReason().isBlank())
                ? user.getLockReason()
                : "Vi phạm tiêu chuẩn cộng đồng";

        String durationInfo = (user.getLockedUntil() != null)
                ? " đến " + user.getLockedUntil().format(LOCK_TIME_FORMATTER)
                : " vĩnh viễn";

        throw new ForbiddenException("Tài khoản của bạn đã bị khóa" + durationInfo + ". Lý do: " + reason);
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