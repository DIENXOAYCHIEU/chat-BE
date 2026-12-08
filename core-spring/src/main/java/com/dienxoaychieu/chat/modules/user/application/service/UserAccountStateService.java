package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundUserContext;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundUserResolverPort;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Quản lý cập nhật trạng thái khóa/mở khóa và thu hồi refresh token của tài khoản
@Service
@RequiredArgsConstructor
public class UserAccountStateService implements InboundUserResolverPort {

    private final UserQueryService userQueryService;
    private final UserRepository userRepository;

    @Transactional
    public void validateAndAutoUnlockIfExpired(User user) {
        if (user == null || !user.isLocked()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isBefore(now)) {
            user.setLocked(false);
            user.setLockedUntil(null);
            user.setLockReason(null);
            userRepository.save(user);
            return;
        }

        String reason = (user.getLockReason() != null && !user.getLockReason().isBlank())
                ? user.getLockReason()
                : "Vi phạm tiêu chuẩn cộng đồng";

        String durationInfo = (user.getLockedUntil() != null)
                ? " đến " + user.getLockedUntil().format(AppConstants.LOCK_TIME_FORMATTER)
                : " vĩnh viễn";

        throw new ForbiddenException("Tài khoản của bạn đã bị khóa" + durationInfo + ". Lý do: " + reason);
    }

    @Transactional
    public void revokeRefreshToken(User user) {
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public InboundUserContext resolveActiveUser(String username) {
        User user = userQueryService.findByUsername(username);
        validateAndAutoUnlockIfExpired(user);
        return new InboundUserContext(user.getId(), user.getUsername(), user.getName(), user.getRole());
    }
}
