package com.dienxoaychieu.chat.modules.user.application;

import com.dienxoaychieu.chat.modules.auth.api.dto.RegisterRequest;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.modules.user.domain.UserRepository;
import com.dienxoaychieu.chat.shared.web.interfaces.ICreate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Kiểm tra trùng lặp và tạo tài khoản người dùng mới chưa xác thực
@Service("userCreateService")
@RequiredArgsConstructor
public class UserCreateService implements ICreate<User, RegisterRequest> {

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
