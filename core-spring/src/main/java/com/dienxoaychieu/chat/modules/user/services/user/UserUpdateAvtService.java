package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.core.validators.ImageFileValidator;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.services.storage.LocalFileStorageService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Cập nhật ảnh đại diện (avatar) cá nhân và xóa ảnh cũ
@Service("userUpdateAvtService")
@RequiredArgsConstructor
public class UserUpdateAvtService implements IUpdate<UserDto, MultipartFile> {

    private final BaseUserService baseUserService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final LocalFileStorageService fileStorage;
    private final ImageFileValidator imageFileValidator;

    // Kiểm tra tệp ảnh, tải lên ảnh đại diện mới, cập nhật DB và dọn dẹp ảnh đại diện cũ
    @Override
    @Transactional
    public UserDto update(MultipartFile file) {
        imageFileValidator.validate(file);

        User currentUser = baseUserService.getCurrentUser();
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
