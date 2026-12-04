package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.repositories.BannedWordRepository;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.BannedWordResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationAlertDetailResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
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
