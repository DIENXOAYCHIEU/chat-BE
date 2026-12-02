package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.modules.user.dtos.user.UpdateProfileRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userUpdateProfileService")
@RequiredArgsConstructor
public class UserUpdateProfileService implements IUpdate<UserDto, UpdateProfileRequest> {

    private final IBaseUserService userQueryService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserDto update(UpdateProfileRequest request) {
        User currentUser = userQueryService.getCurrentUser();

        String newPhone = request.getPhone().trim();
        if (!newPhone.equals(currentUser.getPhone())) {
            userQueryService.existsByPhone(newPhone);
            currentUser.setPhone(newPhone);
        }

        currentUser.setName(request.getName().trim());
        currentUser.setBio(request.getBio() != null ? request.getBio().trim() : null);

        User updatedUser = userRepository.save(currentUser);
        return userMapper.toUserDto(updatedUser);
    }
}
