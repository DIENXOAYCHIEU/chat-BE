package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.modules.admin.validators.AdminTargetUserValidator;
import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.services.user.UserSessionControlService;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUpdateUserStatusRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminUserMapper;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khóa hoặc mở khóa tài khoản người dùng và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminUpdateUserStatusService implements IUpdate<AdminUserResponse, AdminUpdateUserStatusRequest> {

    private final UserRepository userRepository;
    private final BaseUserService baseUserService;
    private final AdminUserMapper adminUserMapper;
    private final UserSessionControlService userSessionControlService;
    private final AdminAuditLogService adminAuditLogService;
    private final AdminTargetUserValidator adminTargetUserValidator;

    // Khóa hoặc mở khóa tài khoản người dùng; khi khóa sẽ thu hồi phiên và ngắt kết nối realtime ngay lập tức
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
        if (lock) {
            userSessionControlService.blacklistAndForceDisconnect(saved, request.getLockReason());
        }

        adminAuditLogService.record(
                lock ? AuditActionEnum.LOCK_USER : AuditActionEnum.UNLOCK_USER,
                "USER",
                saved.getId(),
                request.getLockReason(),
                "username=" + saved.getUsername() + ", lockedUntil=" + request.getLockedUntil()
        );

        return adminUserMapper.toAdminUserResponse(saved);
    }
}
