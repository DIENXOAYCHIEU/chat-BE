package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.common.port.FileStoragePort;
import com.dienxoaychieu.chat.modules.user.api.mapper.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.infrastructure.storage.ImageFileValidator;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Cập nhật ảnh bìa (background) cá nhân và xóa ảnh cũ
@Service("userUpdateBgService")
@RequiredArgsConstructor
public class UserUpdateBgService implements UpdateUseCase<UserDto, MultipartFile> {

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
