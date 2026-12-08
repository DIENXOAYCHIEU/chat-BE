package com.dienxoaychieu.chat.modules.notification.application.helper;

import com.dienxoaychieu.chat.modules.notification.api.dto.request.AdminNotificationCreateRequest;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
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
