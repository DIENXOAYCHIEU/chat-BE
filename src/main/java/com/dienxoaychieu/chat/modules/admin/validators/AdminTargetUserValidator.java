package com.dienxoaychieu.chat.modules.admin.validators;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminTargetUserValidator implements IValidate<User> {

    private final IBaseUserService userQueryService;

    @Override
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