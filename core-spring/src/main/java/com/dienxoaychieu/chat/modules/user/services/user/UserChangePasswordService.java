package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.user.ChangePasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Đổi mật khẩu tài khoản hiện tại và thu hồi refresh token cũ
@Service("userChangePasswordService")
@RequiredArgsConstructor
public class UserChangePasswordService implements IUpdate<UserDto, ChangePasswordRequest> {

    private final BaseUserService baseUserService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    // Kiểm tra mật khẩu cũ, cập nhật mật khẩu mới và thu hồi phiên đăng nhập cũ
    @Override
    @Transactional
    public UserDto update(ChangePasswordRequest request) {
        User currentUser = baseUserService.getCurrentUser();

        if (!passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword())) {
            throw new BadRequestException("Mật khẩu cũ không chính xác");
        }

        if (!request.getNewPassword().equals(request.getConfirmed())) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }

        if (passwordEncoder.matches(request.getNewPassword(), currentUser.getPassword())) {
            throw new BadRequestException("Mật khẩu mới không được trùng với mật khẩu cũ");
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        baseUserService.revokeRefreshToken(currentUser);
        User updatedUser = userRepository.save(currentUser);

        return userMapper.toUserDto(updatedUser);
    }
}
