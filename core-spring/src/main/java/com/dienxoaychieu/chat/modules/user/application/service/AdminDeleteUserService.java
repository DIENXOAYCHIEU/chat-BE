package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.application.service.UserAccountStateService;
import com.dienxoaychieu.chat.modules.user.event.UserLockedEvent;
import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.application.helper.AdminTargetUserValidator;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa mềm tài khoản người dùng, thu hồi phiên và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminDeleteUserService implements DeleteUseCase<Void, Long> {

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final UserAccountStateService userAccountStateService;
    private final ApplicationEventPublisher eventPublisher;
    private final AdminTargetUserValidator adminTargetUserValidator;

    // Xóa mềm tài khoản, thu hồi phiên làm việc và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public Void delete(Long userId) {
        User targetUser = baseUserService.findById(userId);
        adminTargetUserValidator.validate(targetUser);

        userAccountStateService.revokeRefreshToken(targetUser);
        userRepository.save(targetUser);
        userRepository.delete(targetUser);

        eventPublisher.publishEvent(new UserLockedEvent(targetUser.getId(), targetUser.getUsername(), "Tài khoản của bạn đã bị quản trị viên vô hiệu hóa"
        ));
        eventPublisher.publishEvent(new AuditLogEvent("DELETE_USER",
                "USER",
                targetUser.getId(),
                "Xóa mềm tài khoản người dùng",
                "username=" + targetUser.getUsername()
        ));
        return null;
    }
}
