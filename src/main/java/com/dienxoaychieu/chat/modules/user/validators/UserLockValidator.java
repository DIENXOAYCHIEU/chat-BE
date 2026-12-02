package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserLockValidator implements IValidate<User> {

    private final IBaseUserService baseUserService;

    @Override
    public void validate(User user) {
        baseUserService.validateAndAutoUnlockIfExpired(user);
    }
}