package com.dienxoaychieu.chat.modules.admin.dtos.moderation;

import com.dienxoaychieu.chat.core.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.enums.ViolationCategoryEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModerationAlertResponse {
    private Long id;
    private ModerationTargetTypeEnum targetType;
    private Long targetId;
    private Long offenderUserId;
    private String offenderUsername;
    private Long roomId;
    private String roomName;
    private ViolationCategoryEnum category;
    private Double aiConfidenceScore;
    private String aiSummary;
    private String flaggedContent;
    private ModerationStatusEnum status;
    private ModerationActionEnum actionTaken;
    private Long reviewedByAdminId;
    private Long reportedByUserId;
    private String reportedByUsername;
    private String reportReason;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
}
