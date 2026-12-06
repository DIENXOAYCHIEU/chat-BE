package com.dienxoaychieu.chat.modules.admin.helpers.moderation;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.services.user.UserSessionControlService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Thực thi khóa tài khoản, thu hồi refresh token và ngắt phiên kết nối realtime
@Component
@RequiredArgsConstructor
public class ModerationAccountLockHelper {

    private final UserRepository userRepository;
    private final BaseUserService baseUserService;
    private final UserSessionControlService userSessionControlService;

    public void lockUserAccount(User offender, String reason, LocalDateTime lockedUntil) {
        offender.setLocked(true);
        offender.setLockReason(reason);
        offender.setLockedUntil(lockedUntil);
        baseUserService.revokeRefreshToken(offender);
        userRepository.save(offender);
        userSessionControlService.blacklistAndForceDisconnect(offender, reason);
    }
}
