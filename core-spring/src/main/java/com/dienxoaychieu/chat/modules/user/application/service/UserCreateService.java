package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.auth.api.dto.request.RegisterRequest;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Kiểm tra trùng lặp và tạo tài khoản người dùng mới chưa xác thực
@Service("userCreateService")
@RequiredArgsConstructor
public class UserCreateService implements CreateUseCase<User, RegisterRequest> {

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final PasswordEncoder passwordEncoder;

    // Kiểm tra trùng lặp email/username, mã hóa mật khẩu và tạo tài khoản người dùng mới
    @Override
    @Transactional
    public User create(RegisterRequest request) {
        baseUserService.existsByEmail(request.getEmail());
        baseUserService.existsByUsername(request.getUsername());

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .name(request.getName())
                .password(hashedPassword)
                .isVerified(false)
                .build();

        return userRepository.save(user);
    }
}
