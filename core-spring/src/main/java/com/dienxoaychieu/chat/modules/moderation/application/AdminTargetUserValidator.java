package com.dienxoaychieu.chat.modules.moderation.application;

import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.enums.RoleEnum;
import com.dienxoaychieu.chat.shared.exceptions.BadRequestException;
import com.dienxoaychieu.chat.shared.exceptions.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra quyền quản trị trước khi thao tác lên tài khoản mục tiêu
@Component
@RequiredArgsConstructor
public class AdminTargetUserValidator {

    private final UserQueryService userQueryService;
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
