package com.dienxoaychieu.chat.mappers;

import com.dienxoaychieu.chat.dtos.auth.LoginResponse;
import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthMapper {

    private final ModelMapper modelMapper;

    public LoginResponse toLoginResponse(String accessToken, String refreshToken, User user) {
        UserDto userDto = toUserDto(user);
        return new LoginResponse(accessToken, refreshToken, userDto);
    }

    public UserDto toUserDto(User user) {
        return modelMapper.map(user, UserDto.class);
    }
}
