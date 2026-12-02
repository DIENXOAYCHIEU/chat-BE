package com.dienxoaychieu.chat.modules.user.mappers;

import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.core.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthMapper {

    private final UserMapper userMapper;

    public LoginResponse toLoginResponse(String accessToken, User user) {
        UserDto userDto = userMapper.toUserDto(user);
        return new LoginResponse(accessToken, userDto);
    }
}
