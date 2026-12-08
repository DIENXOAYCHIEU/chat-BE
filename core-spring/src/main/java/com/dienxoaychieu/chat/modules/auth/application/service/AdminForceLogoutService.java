package com.dienxoaychieu.chat.modules.auth.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.application.helper.AdminTargetUserValidator;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Buộc đăng xuất người dùng tức thì qua Redis blacklist và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminForceLogoutService implements UpdateUseCase<Void, Long> {

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;
    private final UserSessionControlService userSessionControlService;
    private final ApplicationEventPublisher eventPublisher;
    private final AdminTargetUserValidator adminTargetUserValidator;

    // Thu hồi Refresh Token, đưa userId vào Redis blacklist tạm thời và gửi FORCE_DISCONNECT tới realtime-go
    @Override
    @Transactional
    public Void update(Long userId) {
        User targetUser = baseUserService.findById(userId);
        adminTargetUserValidator.validate(targetUser);

        userAccountStateService.revokeRefreshToken(targetUser);
        userRepository.save(targetUser);

        userSessionControlService.blacklistAndForceDisconnect(
                targetUser,
                "Quản trị viên đã cưỡng chế đăng xuất phiên làm việc của bạn"
        );
        eventPublisher.publishEvent(new AuditLogEvent("FORCE_LOGOUT_USER",
                "USER",
                targetUser.getId(),
                "Cưỡng chế đăng xuất toàn bộ thiết bị",
                "username=" + targetUser.getUsername()
        ));
        return null;
    }
}
