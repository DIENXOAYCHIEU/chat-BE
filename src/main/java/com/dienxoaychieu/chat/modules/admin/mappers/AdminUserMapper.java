package com.dienxoaychieu.chat.modules.admin.mappers;

import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserDetailResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.user.AdminUserResponse;
import com.dienxoaychieu.chat.core.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminUserMapper {

    private final ModelMapper modelMapper;

    public AdminUserResponse toAdminUserResponse(User user) {
        if (user == null) {
            return null;
        }
        AdminUserResponse response = modelMapper.map(user, AdminUserResponse.class);
        response.setAvatarUrl(user.getAvatar());
        response.setDeleted(user.getDeletedAt() != null);
        return response;
    }

    public AdminUserDetailResponse toAdminUserDetailResponse(
            User user,
            long totalRoomsJoined,
            long totalMessagesSent,
            long violationCount
    ) {
        if (user == null) {
            return null;
        }
        AdminUserDetailResponse response = modelMapper.map(user, AdminUserDetailResponse.class);
        response.setAvatarUrl(user.getAvatar());
        response.setBackgroundUrl(user.getBgUrl());
        response.setDeleted(user.getDeletedAt() != null);
        response.setTotalRoomsJoined(totalRoomsJoined);
        response.setTotalMessagesSent(totalMessagesSent);
        response.setViolationCount(violationCount);
        return response;
    }

    public Page<AdminUserResponse> toAdminUserResponsePage(Page<User> userPage) {
        return userPage.map(this::toAdminUserResponse);
    }
}