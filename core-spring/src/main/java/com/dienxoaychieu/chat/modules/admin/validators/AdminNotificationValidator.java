package com.dienxoaychieu.chat.modules.admin.validators;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationCreateRequest;
import org.springframework.stereotype.Component;

// Kiểm tra quyền và dữ liệu tạo thông báo quản trị hệ thống
@Component
public class AdminNotificationValidator {

    public void validateCreateRequest(User currentUser, AdminNotificationCreateRequest request) {
        if (currentUser.getRole() != RoleEnum.ADMIN && currentUser.getRole() != RoleEnum.DEV) {
            throw new ForbiddenException("Bạn không có quyền gửi thông báo hệ thống");
        }

        if (request.getTargetType() == NotificationTargetEnum.SPECIFIC
                && (request.getRecipientIds() == null || request.getRecipientIds().isEmpty())) {
            throw new BadRequestException("Vui lòng chọn ít nhất một người nhận thông báo");
        }
    }
}
