package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.auth.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userCreateService")
@RequiredArgsConstructor
public class UserCreateService implements ICreate<User, RegisterRequest> {

    private final UserRepository userRepository;
    private final IBaseUserService baseUserService;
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
