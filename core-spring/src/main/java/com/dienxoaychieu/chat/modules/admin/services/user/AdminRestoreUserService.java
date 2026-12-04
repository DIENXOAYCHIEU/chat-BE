package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.interfaces.IRestore;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminUserMapper;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khôi phục tài khoản người dùng đã xóa mềm và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminRestoreUserService implements IRestore<AdminUserResponse, Long> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;
    private final AdminAuditLogService adminAuditLogService;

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

        adminAuditLogService.record(
                AuditActionEnum.RESTORE_USER,
                "USER",
                rawUser.getId(),
                "Khôi phục tài khoản đã xóa mềm",
                "username=" + rawUser.getUsername()
        );
        return adminUserMapper.toAdminUserResponse(rawUser);
    }
}
