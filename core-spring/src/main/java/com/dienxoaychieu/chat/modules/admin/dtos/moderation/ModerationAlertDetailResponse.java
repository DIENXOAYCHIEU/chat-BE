package com.dienxoaychieu.chat.modules.admin.dtos.moderation;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModerationAlertDetailResponse {
    private ModerationAlertResponse alert;
    private long offenderPriorViolations;
    private String adminNote;
    private List<AdminModerationMessageResponse> surroundingMessages;
}
