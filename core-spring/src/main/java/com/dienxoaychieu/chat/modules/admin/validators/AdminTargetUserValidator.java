package com.dienxoaychieu.chat.modules.admin.validators;

import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra quyền quản trị trước khi thao tác lên tài khoản mục tiêu
@Component
@RequiredArgsConstructor
public class AdminTargetUserValidator {

    private final BaseUserService userQueryService;
    public void validate(User targetUser) {
        User currentOperator = userQueryService.getCurrentUser();

        if (currentOperator.getId().equals(targetUser.getId())) {
            throw new BadRequestException("Không thể tự thực hiện thao tác quản trị lên chính tài khoản của mình");
        }

        if (targetUser.getRole() == RoleEnum.DEV && currentOperator.getRole() != RoleEnum.DEV) {
            throw new ForbiddenException("Không đủ quyền hạn để thao tác trên tài khoản DEV");
        }
    }
}
