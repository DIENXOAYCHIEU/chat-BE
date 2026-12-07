package com.dienxoaychieu.chat.modules.moderation.application;

import com.dienxoaychieu.chat.modules.user.application.UserAccountStateService;
import com.dienxoaychieu.chat.shared.events.UserLockedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.modules.user.domain.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Thực thi khóa tài khoản, thu hồi refresh token và ngắt phiên kết nối realtime
@Component
@RequiredArgsConstructor
public class ModerationAccountLockHelper {

    private final ApplicationEventPublisher eventPublisher;

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;

    public void lockUserAccount(User offender, String reason, LocalDateTime lockedUntil) {
        offender.setLocked(true);
        offender.setLockReason(reason);
        offender.setLockedUntil(lockedUntil);
        userAccountStateService.revokeRefreshToken(offender);
        userRepository.save(offender);
        eventPublisher.publishEvent(new UserLockedEvent(offender.getId(), offender.getUsername(), reason));
    }
}
