package com.dienxoaychieu.chat.mappers.user;

import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final ModelMapper modelMapper;

    public UserDto toUserDto(User user) {
        if (user == null) {
            return null;
        }
        return modelMapper.map(user, UserDto.class);
    }
}
