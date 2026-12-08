package com.dienxoaychieu.chat.modules.notification.api.dto.request;

import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminNotificationCreateRequest {

    @NotNull(message = "Phạm vi người nhận không được để trống")
    private NotificationTargetEnum targetType;

    // Truyền danh sách userId nếu targetType = SPECIFIC (để trống/null nếu targetType = ALL)
    private List<Long> recipientIds;

    @Builder.Default
    private NotificationTypeEnum type = NotificationTypeEnum.ADMIN_ANNOUNCEMENT;

    @Size(max = 150, message = "Tiêu đề tối đa 150 ký tự")
    private String title;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    @Size(max = 500, message = "Nội dung thông báo tối đa 500 ký tự")
    private String content;
}
