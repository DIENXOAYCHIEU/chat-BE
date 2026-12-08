package com.dienxoaychieu.chat.modules.moderation.infrastructure;

import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ModerationResultPayload(
        Long messageId,
        double aiConfidenceScore,
        boolean flagged,
        String category,
        String aiSummary
) {
    public boolean isViolated(double threshold) {
        return flagged || aiConfidenceScore >= threshold;
    }

    public ViolationCategoryEnum resolvedCategory() {
        if (category == null || category.isBlank()) {
            return ViolationCategoryEnum.OTHER;
        }
        try {
            return ViolationCategoryEnum.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return ViolationCategoryEnum.OTHER;
        }
    }

    public String resolvedSummary(ViolationCategoryEnum resolvedCat) {
        return (aiSummary != null && !aiSummary.isBlank())
                ? aiSummary
                : "AI phát hiện dấu hiệu vi phạm (" + resolvedCat.name() + ")";
    }
}
