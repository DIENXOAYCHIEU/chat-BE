package com.dienxoaychieu.chat.modules.notification.api.dto.request;

import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRespondRequest {

    @NotNull(message = "ID thông báo không được để trống")
    private Long notificationId;

    // Chỉ nhận ACCEPTED hoặc REJECTED
    @NotNull(message = "Trạng thái phản hồi không được để trống")
    private NotificationStatusEnum status;
}
