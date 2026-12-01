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

@Service("userUpdateAvtService")
@RequiredArgsConstructor
public class UserUpdateAvtService implements IUpdate<UserDto, MultipartFile> {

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
        String oldAvatarUrl = currentUser.getAvatar();

        String newAvatarUrl = fileStorage.uploadFile(file, "avatars");

        currentUser.setAvatar(newAvatarUrl);
        User updatedUser = userRepository.save(currentUser);

        if (oldAvatarUrl != null && !oldAvatarUrl.isBlank()) {
            fileStorage.deleteFile(oldAvatarUrl);
        }

        return userMapper.toUserDto(updatedUser);
    }
}
