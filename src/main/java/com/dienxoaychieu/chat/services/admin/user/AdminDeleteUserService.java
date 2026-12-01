package com.dienxoaychieu.chat.services.admin.user;

import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDeleteUserService implements IDelete<Void, Long> {

    private final UserRepository userRepository;

    @Qualifier("adminTargetUserValidator")
    private final IValidate<User> adminTargetUserValidator;

    @Override
    @Transactional
    public Void delete(Long userId) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        adminTargetUserValidator.validate(targetUser);

        targetUser.setRefreshToken(null);
        targetUser.setRefreshTokenExpiry(null);
        userRepository.save(targetUser);
        userRepository.delete(targetUser);
        return null;
    }
}