package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.modules.admin.validators.AdminTargetUserValidator;
import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.services.user.UserSessionControlService;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Buộc đăng xuất người dùng tức thì qua Redis blacklist và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminForceLogoutService implements IUpdate<Void, Long> {

    private final UserRepository userRepository;
    private final BaseUserService baseUserService;
    private final UserSessionControlService userSessionControlService;
    private final AdminAuditLogService adminAuditLogService;
    private final AdminTargetUserValidator adminTargetUserValidator;

    // Thu hồi Refresh Token, đưa userId vào Redis blacklist tạm thời và gửi FORCE_DISCONNECT tới realtime-go
    @Override
    @Transactional
    public Void update(Long userId) {
        User targetUser = baseUserService.findById(userId);
        adminTargetUserValidator.validate(targetUser);

        baseUserService.revokeRefreshToken(targetUser);
        userRepository.save(targetUser);

        userSessionControlService.blacklistAndForceDisconnect(
                targetUser,
                "Quản trị viên đã cưỡng chế đăng xuất phiên làm việc của bạn"
        );
        adminAuditLogService.record(
                AuditActionEnum.FORCE_LOGOUT_USER,
                "USER",
                targetUser.getId(),
                "Cưỡng chế đăng xuất toàn bộ thiết bị",
                "username=" + targetUser.getUsername()
        );
        return null;
    }
}
