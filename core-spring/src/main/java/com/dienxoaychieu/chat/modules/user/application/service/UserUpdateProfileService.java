package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.api.mapper.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.request.UpdateProfileRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật thông tin hồ sơ cá nhân của người dùng
@Service("userUpdateProfileService")
@RequiredArgsConstructor
public class UserUpdateProfileService implements UpdateUseCase<UserDto, UpdateProfileRequest> {

    private final UserQueryService baseUserService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    // Cập nhật tên hiển thị và tiểu sử của người dùng đang đăng nhập
    @Override
    @Transactional
    public UserDto update(UpdateProfileRequest request) {
        User currentUser = baseUserService.getCurrentUser();

        currentUser.setName(request.getName().trim());
        currentUser.setBio(request.getBio() != null && !request.getBio().isBlank() ? request.getBio().trim() : null);

        User updatedUser = userRepository.save(currentUser);
        return userMapper.toUserDto(updatedUser);
    }
}
