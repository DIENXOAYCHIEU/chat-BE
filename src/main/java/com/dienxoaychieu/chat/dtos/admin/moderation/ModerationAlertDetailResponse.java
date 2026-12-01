package com.dienxoaychieu.chat.dtos.admin.moderation;

import com.dienxoaychieu.chat.dtos.message.MessageResponse;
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
    private List<MessageResponse> surroundingMessages;
}