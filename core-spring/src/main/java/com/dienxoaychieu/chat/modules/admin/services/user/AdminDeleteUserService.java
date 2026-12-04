package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.modules.admin.validators.AdminTargetUserValidator;
import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.services.user.UserSessionControlService;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa mềm tài khoản người dùng, thu hồi phiên và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminDeleteUserService implements IDelete<Void, Long> {

    private final UserRepository userRepository;
    private final BaseUserService baseUserService;
    private final UserSessionControlService userSessionControlService;
    private final AdminAuditLogService adminAuditLogService;
    private final AdminTargetUserValidator adminTargetUserValidator;

    // Xóa mềm tài khoản, thu hồi phiên làm việc và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public Void delete(Long userId) {
        User targetUser = baseUserService.findById(userId);
        adminTargetUserValidator.validate(targetUser);

        baseUserService.revokeRefreshToken(targetUser);
        userRepository.save(targetUser);
        userRepository.delete(targetUser);

        userSessionControlService.blacklistAndForceDisconnect(
                targetUser,
                "Tài khoản của bạn đã bị quản trị viên vô hiệu hóa"
        );
        adminAuditLogService.record(
                AuditActionEnum.DELETE_USER,
                "USER",
                targetUser.getId(),
                "Xóa mềm tài khoản người dùng",
                "username=" + targetUser.getUsername()
        );
        return null;
    }
}
