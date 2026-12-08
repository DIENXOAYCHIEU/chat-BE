package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageService;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.api.mapper.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.BannedWordResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertDetailResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.BannedWordRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Truy vấn danh sách, chi tiết cảnh báo vi phạm và danh sách từ khóa cấm
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModerationQueryService {

    private final ModerationAlertRepository moderationAlertRepository;
    private final BannedWordRepository bannedWordRepository;
    private final BaseMessageService baseMessageService;
    private final AdminModerationMapper adminModerationMapper;
    public Page<ModerationAlertResponse> getAlerts(
            ModerationStatusEnum status,
            ModerationTargetTypeEnum targetType,
            ViolationCategoryEnum category,
            Pageable pageable
    ) {
        Page<ModerationAlert> alertPage = moderationAlertRepository.filterAlerts(
                status, targetType, category, pageable
        );
        return adminModerationMapper.toAlertResponsePage(alertPage);
    }
    public ModerationAlertDetailResponse getAlertDetail(Long alertId) {
        ModerationAlert alert = moderationAlertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cảnh báo kiểm duyệt"));

        long priorViolations = moderationAlertRepository.countByOffenderIdAndStatus(
                alert.getOffender().getId(),
                ModerationStatusEnum.CONFIRMED
        );

        List<AdminModerationMessageResponse> contextMessages = Collections.emptyList();
        if (alert.getTargetType() == ModerationTargetTypeEnum.MESSAGE && alert.getRoom() != null) {
            List<Message> rawMessages = baseMessageService.findContextMessages(
                    alert.getRoom().getId(), alert.getTargetId(), 5
            );
            contextMessages = rawMessages.stream()
                    .map(adminModerationMapper::toModerationMessageResponse)
                    .toList();
        }

        return adminModerationMapper.toAlertDetailResponse(alert, priorViolations, contextMessages);
    }
    public Page<BannedWordResponse> getBannedWords(String keyword, Pageable pageable) {
        Page<BannedWord> wordPage = bannedWordRepository.searchBannedWords(keyword, pageable);
        return adminModerationMapper.toBannedWordResponsePage(wordPage);
    }
}
