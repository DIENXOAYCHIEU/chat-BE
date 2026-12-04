package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.modules.admin.validators.AdminTargetUserValidator;
import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUpdateUserRoleRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminUserMapper;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thay đổi vai trò hệ thống của người dùng (chỉ dành cho DEV)
@Service
@RequiredArgsConstructor
public class AdminUpdateUserRoleService implements IUpdate<AdminUserResponse, AdminUpdateUserRoleRequest> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;
    private final AdminAuditLogService adminAuditLogService;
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

        adminAuditLogService.record(
                AuditActionEnum.UPDATE_USER_ROLE,
                "USER",
                saved.getId(),
                null,
                "username=" + saved.getUsername() + ", role=" + oldRole + " -> " + request.getRole()
        );
        return adminUserMapper.toAdminUserResponse(saved);
    }
}
