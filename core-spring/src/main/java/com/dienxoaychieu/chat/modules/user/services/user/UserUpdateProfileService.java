package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.user.UpdateProfileRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật thông tin hồ sơ cá nhân của người dùng
@Service("userUpdateProfileService")
@RequiredArgsConstructor
public class UserUpdateProfileService implements IUpdate<UserDto, UpdateProfileRequest> {

    private final BaseUserService baseUserService;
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
