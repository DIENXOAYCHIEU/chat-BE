package com.dienxoaychieu.chat.modules.admin.services.user;

import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDeleteUserService implements IDelete<Void, Long> {

    private final UserRepository userRepository;
    private final IBaseUserService baseUserService;

    @Qualifier("adminTargetUserValidator")
    private final IValidate<User> adminTargetUserValidator;

    @Override
    @Transactional
    public Void delete(Long userId) {
        User targetUser = baseUserService.findById(userId);
        adminTargetUserValidator.validate(targetUser);

        baseUserService.revokeRefreshToken(targetUser);
        userRepository.save(targetUser);
        userRepository.delete(targetUser);
        return null;
    }
}