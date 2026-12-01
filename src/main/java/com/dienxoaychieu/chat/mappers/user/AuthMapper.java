package com.dienxoaychieu.chat.mappers.user;

import com.dienxoaychieu.chat.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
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
