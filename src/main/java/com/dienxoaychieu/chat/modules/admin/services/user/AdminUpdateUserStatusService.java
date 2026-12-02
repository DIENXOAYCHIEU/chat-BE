package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUpdateUserStatusRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUpdateUserStatusService implements IUpdate<AdminUserResponse, AdminUpdateUserStatusRequest> {

    private final UserRepository userRepository;
    private final IBaseUserService baseUserService;
    private final AdminUserMapper adminUserMapper;

    @Qualifier("adminTargetUserValidator")
    private final IValidate<User> adminTargetUserValidator;

    @Override
    @Transactional
    public AdminUserResponse update(AdminUpdateUserStatusRequest request) {
        User targetUser = baseUserService.findById(request.getUserId());
        adminTargetUserValidator.validate(targetUser);

        boolean lock = Boolean.TRUE.equals(request.getIsLocked());
        targetUser.setLocked(lock);

        if (lock) {
            targetUser.setLockReason(request.getLockReason());
            targetUser.setLockedUntil(request.getLockedUntil());
            baseUserService.revokeRefreshToken(targetUser);
        } else {
            targetUser.setLockReason(null);
            targetUser.setLockedUntil(null);
        }

        User saved = userRepository.save(targetUser);
        return adminUserMapper.toAdminUserResponse(saved);
    }
}