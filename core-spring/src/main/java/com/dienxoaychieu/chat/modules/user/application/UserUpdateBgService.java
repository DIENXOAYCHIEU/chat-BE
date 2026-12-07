package com.dienxoaychieu.chat.modules.user.application;

import com.dienxoaychieu.chat.shared.storage.FileStoragePort;
import com.dienxoaychieu.chat.modules.user.api.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.UserDto;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.modules.user.domain.UserRepository;
import com.dienxoaychieu.chat.shared.storage.ImageFileValidator;
import com.dienxoaychieu.chat.shared.web.interfaces.IUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Cập nhật ảnh bìa (background) cá nhân và xóa ảnh cũ
@Service("userUpdateBgService")
@RequiredArgsConstructor
public class UserUpdateBgService implements IUpdate<UserDto, MultipartFile> {

    private final UserQueryService baseUserService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final FileStoragePort fileStorage;
    private final ImageFileValidator imageFileValidator;

    // Kiểm tra tệp ảnh, tải lên ảnh bìa mới, cập nhật DB và dọn dẹp ảnh bìa cũ
    @Override
    @Transactional
    public UserDto update(MultipartFile file) {
        imageFileValidator.validate(file);

        User currentUser = baseUserService.getCurrentUser();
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
