package com.dienxoaychieu.chat.services.admin.user;

import com.dienxoaychieu.chat.dtos.admin.user.AdminUpdateUserRoleRequest;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserResponse;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.mappers.admin.AdminUserMapper;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUpdateUserRoleService implements IUpdate<AdminUserResponse, AdminUpdateUserRoleRequest> {

    private final UserRepository userRepository;
    private final AdminUserMapper adminUserMapper;

    @Qualifier("adminTargetUserValidator")
    private final IValidate<User> adminTargetUserValidator;

    @Override
    @Transactional
    public AdminUserResponse update(AdminUpdateUserRoleRequest request) {
        User targetUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        adminTargetUserValidator.validate(targetUser);

        targetUser.setRole(request.getRole());
        User saved = userRepository.save(targetUser);
        return adminUserMapper.toAdminUserResponse(saved);
    }
}