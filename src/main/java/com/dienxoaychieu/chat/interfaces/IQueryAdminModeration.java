package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.common.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.common.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.dtos.admin.moderation.BannedWordResponse;
import com.dienxoaychieu.chat.dtos.admin.moderation.ModerationAlertDetailResponse;
import com.dienxoaychieu.chat.dtos.admin.moderation.ModerationAlertResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryAdminModeration {

    Page<ModerationAlertResponse> getAlerts(
            ModerationStatusEnum status,
            ModerationTargetTypeEnum targetType,
            ViolationCategoryEnum category,
            Pageable pageable
    );

    ModerationAlertDetailResponse getAlertDetail(Long alertId);

    Page<BannedWordResponse> getBannedWords(String keyword, Pageable pageable);
}