package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.user.api.mapper.AdminUserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.RestoreUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khôi phục tài khoản người dùng đã xóa mềm và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminRestoreUserService implements RestoreUseCase<AdminUserResponse, Long> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;
    private final ApplicationEventPublisher eventPublisher;

    // Khôi phục tài khoản đã xóa mềm và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public AdminUserResponse restore(Long userId) {
        User rawUser = userRepository.findRawById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        if (rawUser.getDeletedAt() == null) {
            throw new BadRequestException("Tài khoản này đang hoạt động, không cần khôi phục");
        }

        userRepository.restoreUserById(userId);
        rawUser.setDeletedAt(null);

        eventPublisher.publishEvent(new AuditLogEvent("RESTORE_USER",
                "USER",
                rawUser.getId(),
                "Khôi phục tài khoản đã xóa mềm",
                "username=" + rawUser.getUsername()
        ));
        return adminUserMapper.toAdminUserResponse(rawUser);
    }
}
