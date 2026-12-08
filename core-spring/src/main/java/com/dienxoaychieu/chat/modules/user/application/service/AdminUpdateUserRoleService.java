package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.application.helper.AdminTargetUserValidator;
import com.dienxoaychieu.chat.modules.user.api.mapper.AdminUserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.request.AdminUpdateUserRoleRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thay đổi vai trò hệ thống của người dùng (chỉ dành cho DEV)
@Service
@RequiredArgsConstructor
public class AdminUpdateUserRoleService implements UpdateUseCase<AdminUserResponse, AdminUpdateUserRoleRequest> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final AdminTargetUserValidator adminTargetUserValidator;

    // Thay đổi vai trò người dùng và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public AdminUserResponse update(AdminUpdateUserRoleRequest request) {
        User targetUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        adminTargetUserValidator.validate(targetUser);

        RoleEnum oldRole = targetUser.getRole();
        targetUser.setRole(request.getRole());
        User saved = userRepository.save(targetUser);

        eventPublisher.publishEvent(new AuditLogEvent("UPDATE_USER_ROLE",
                "USER",
                saved.getId(),
                null,
                "username=" + saved.getUsername() + ", role=" + oldRole + " -> " + request.getRole()
        ));
        return adminUserMapper.toAdminUserResponse(saved);
    }
}
