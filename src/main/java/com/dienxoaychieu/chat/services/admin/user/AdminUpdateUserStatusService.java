package com.dienxoaychieu.chat.services.admin.user;

import com.dienxoaychieu.chat.dtos.admin.user.AdminUpdateUserStatusRequest;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserResponse;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.mappers.admin.AdminUserMapper;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUpdateUserStatusService implements IUpdate<AdminUserResponse, AdminUpdateUserStatusRequest> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;

    @Qualifier("adminTargetUserValidator")
    private final IValidate<User> adminTargetUserValidator;

    @Override
    @Transactional
    public AdminUserResponse update(AdminUpdateUserStatusRequest request) {
        User targetUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        adminTargetUserValidator.validate(targetUser);

        boolean lock = Boolean.TRUE.equals(request.getIsLocked());
        targetUser.setLocked(lock);

        if (lock) {
            targetUser.setLockReason(request.getLockReason());
            targetUser.setLockedUntil(request.getLockedUntil());
            targetUser.setRefreshToken(null);
            targetUser.setRefreshTokenExpiry(null);
        } else {
            targetUser.setLockReason(null);
            targetUser.setLockedUntil(null);
        }

        User saved = userRepository.save(targetUser);
        return adminUserMapper.toAdminUserResponse(saved);
    }
}