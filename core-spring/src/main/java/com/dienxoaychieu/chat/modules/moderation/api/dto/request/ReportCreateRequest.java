package com.dienxoaychieu.chat.modules.moderation.api.dto.request;

import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportCreateRequest {

    @NotNull(message = "Loại đối tượng báo cáo không được để trống")
    private ModerationTargetTypeEnum targetType;

    @NotNull(message = "ID đối tượng báo cáo không được để trống")
    private Long targetId;

    @NotNull(message = "Danh mục vi phạm không được để trống")
    private ViolationCategoryEnum category;

    @Size(max = 500, message = "Lý do báo cáo tối đa 500 ký tự")
    private String reason;
}
