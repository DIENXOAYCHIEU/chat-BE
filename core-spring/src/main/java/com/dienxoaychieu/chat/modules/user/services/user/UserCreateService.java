package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
import com.dienxoaychieu.chat.modules.user.dtos.auth.RegisterRequest;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userCreateService")
@RequiredArgsConstructor
public class UserCreateService implements ICreate<User, RegisterRequest> {

    private final UserRepository userRepository;
    private final IBaseUserService userQueryService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User create(RegisterRequest request) {
        userQueryService.existsByEmail(request.getEmail());
        userQueryService.existsByPhone(request.getPhone());
        userQueryService.existsByUsername(request.getUsername());

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .phone(request.getPhone())
                .name(request.getName())
                .password(hashedPassword)
                .build();

        return userRepository.save(user);
    }
}
