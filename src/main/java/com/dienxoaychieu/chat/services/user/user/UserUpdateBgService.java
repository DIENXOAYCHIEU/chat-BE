package com.dienxoaychieu.chat.services.user.user;

import com.dienxoaychieu.chat.dtos.user.UserDto;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IFileStorage;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.mappers.user.UserMapper;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service("userUpdateBgService")
@RequiredArgsConstructor
public class UserUpdateBgService implements IUpdate<UserDto, MultipartFile> {

    private final IQueryUser userQueryService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final IFileStorage fileStorage;

    @Qualifier("imageFileValidator")
    private final IValidate<MultipartFile> imageFileValidator;

    @Override
    @Transactional
    public UserDto update(MultipartFile file) {
        imageFileValidator.validate(file);

        User currentUser = userQueryService.getCurrentUser();
        String oldBgUrl = currentUser.getBgUrl();

        String newBgUrl = fileStorage.uploadFile(file, "backgrounds");

        currentUser.setBgUrl(newBgUrl);
        User updatedUser = userRepository.save(currentUser);

        if (oldBgUrl != null && !oldBgUrl.isBlank()) {
            fileStorage.deleteFile(oldBgUrl);
        }

        return userMapper.toUserDto(updatedUser);
    }
}
