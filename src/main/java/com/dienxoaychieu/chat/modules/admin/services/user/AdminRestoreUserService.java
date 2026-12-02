package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.interfaces.IRestore;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminUserMapper;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminRestoreUserService implements IRestore<AdminUserResponse, Long> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;

    @Override
    @Transactional
    public AdminUserResponse restore(Long userId) {
        User rawUser = userRepository.findRawById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        if (rawUser.getDeletedAt() == null) {
            throw new BadRequestException("Tài khoản này đang hoạt động, không cần khôi phục");
        }

        userRepository.restoreUserById(userId);
        rawUser.setDeletedAt(null);
        return adminUserMapper.toAdminUserResponse(rawUser);
    }
}