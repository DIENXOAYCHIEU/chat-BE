package com.dienxoaychieu.chat.services.user.user;

import com.dienxoaychieu.chat.dtos.user.ChangePasswordRequest;
import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.UserMapper;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userChangePasswordService")
@RequiredArgsConstructor
public class UserChangePasswordService implements IUpdate<UserDto, ChangePasswordRequest> {

    private final IQueryUser userQueryService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserDto update(ChangePasswordRequest request) {
        User currentUser = userQueryService.getCurrentUser();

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
        User updatedUser = userRepository.save(currentUser);

        return userMapper.toUserDto(updatedUser);
    }
}
