package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.modules.user.api.mapper.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.request.ChangePasswordRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Đổi mật khẩu tài khoản hiện tại và thu hồi refresh token cũ
@Service("userChangePasswordService")
@RequiredArgsConstructor
public class UserChangePasswordService implements UpdateUseCase<UserDto, ChangePasswordRequest> {

    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;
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
        userAccountStateService.revokeRefreshToken(currentUser);
        User updatedUser = userRepository.save(currentUser);

        return userMapper.toUserDto(updatedUser);
    }
}
