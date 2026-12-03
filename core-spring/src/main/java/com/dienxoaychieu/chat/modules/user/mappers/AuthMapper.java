package com.dienxoaychieu.chat.modules.user.mappers;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.modules.user.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthMapper {

    private final UserMapper userMapper;

    // Chuyển đổi Access Token và thực thể User thành LoginResponse DTO
    public LoginResponse toLoginResponse(String accessToken, User user) {
        if (user == null) {
            return null;
        }
        UserDto userDto = userMapper.toUserDto(user);
        return new LoginResponse(accessToken, userDto);
    }
}
