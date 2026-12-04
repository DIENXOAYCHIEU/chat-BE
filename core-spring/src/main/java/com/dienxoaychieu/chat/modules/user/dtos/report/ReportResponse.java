package com.dienxoaychieu.chat.modules.user.dtos.report;

import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.enums.ViolationCategoryEnum;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportResponse {

    private Long id;
    private ModerationTargetTypeEnum targetType;
    private Long targetId;
    private ViolationCategoryEnum category;
    private String reason;
    private ModerationStatusEnum status;
    private LocalDateTime createdAt;
}
