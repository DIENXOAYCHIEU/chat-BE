package com.dienxoaychieu.chat.modules.auth.api.mapper;

import com.dienxoaychieu.chat.modules.auth.api.dto.LoginResponse;
import com.dienxoaychieu.chat.modules.user.api.mapper.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.UserDto;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Chuyển đổi thông tin đăng nhập và User thành LoginResponse DTO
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
