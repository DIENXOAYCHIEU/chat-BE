package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.modules.user.event.UserLockedEvent;
import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.application.helper.AdminTargetUserValidator;
import com.dienxoaychieu.chat.modules.user.api.mapper.AdminUserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.request.AdminUpdateUserStatusRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khóa hoặc mở khóa tài khoản người dùng và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminUpdateUserStatusService implements UpdateUseCase<AdminUserResponse, AdminUpdateUserStatusRequest> {

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;
    private final AdminUserMapper adminUserMapper;
    private final ApplicationEventPublisher eventPublisher;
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
            userAccountStateService.revokeRefreshToken(targetUser);
        } else {
            targetUser.setLockReason(null);
            targetUser.setLockedUntil(null);
        }

        User saved = userRepository.save(targetUser);
        if (lock) {
            eventPublisher.publishEvent(new UserLockedEvent(saved.getId(), saved.getUsername(), request.getLockReason()));
        }

        eventPublisher.publishEvent(new AuditLogEvent(lock ? "LOCK_USER" : "UNLOCK_USER",
                "USER",
                saved.getId(),
                request.getLockReason(),
                "username=" + saved.getUsername() + ", lockedUntil=" + request.getLockedUntil()
        ));

        return adminUserMapper.toAdminUserResponse(saved);
    }
}
