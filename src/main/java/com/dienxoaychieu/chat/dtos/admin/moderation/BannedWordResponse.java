package com.dienxoaychieu.chat.dtos.admin.moderation;

import com.dienxoaychieu.chat.common.enums.ViolationCategoryEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BannedWordResponse {
    private Long id;
    private String keyword;
    private ViolationCategoryEnum category;
    private boolean autoBlock;
    private String createdByUsername;
    private LocalDateTime createdAt;
}