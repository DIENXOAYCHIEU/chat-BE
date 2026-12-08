package com.dienxoaychieu.chat.modules.user.api.mapper;

import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserDetailResponse;
import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi thông tin User sang DTO danh sách và chi tiết quản trị
@Component
@RequiredArgsConstructor
public class AdminUserMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi thực thể User sang AdminUserResponse DTO
    public AdminUserResponse toAdminUserResponse(User user) {
        if (user == null) {
            return null;
        }
        AdminUserResponse response = modelMapper.map(user, AdminUserResponse.class);
        response.setAvatarUrl(user.getAvatar());
        response.setDeleted(user.getDeletedAt() != null);
        return response;
    }

    // Chuyển đổi thực thể User kèm các chỉ số thống kê hoạt động sang AdminUserDetailResponse DTO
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

    // Chuyển đổi danh sách phân trang Page<User> sang Page<AdminUserResponse>
    public Page<AdminUserResponse> toAdminUserResponsePage(Page<User> userPage) {
        return userPage.map(this::toAdminUserResponse);
    }
}
