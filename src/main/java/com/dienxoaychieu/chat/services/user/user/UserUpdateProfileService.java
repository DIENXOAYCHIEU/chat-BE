package com.dienxoaychieu.chat.services.user.user;

import com.dienxoaychieu.chat.dtos.user.UpdateProfileRequest;
import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.UserMapper;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userUpdateProfileService")
@RequiredArgsConstructor
public class UserUpdateProfileService implements IUpdate<UserDto, UpdateProfileRequest> {

    private final IQueryUser userQueryService;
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
