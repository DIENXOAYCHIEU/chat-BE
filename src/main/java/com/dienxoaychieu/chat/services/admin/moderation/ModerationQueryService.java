package com.dienxoaychieu.chat.services.admin.moderation;

import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.common.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.common.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.dtos.admin.moderation.BannedWordResponse;
import com.dienxoaychieu.chat.dtos.admin.moderation.ModerationAlertDetailResponse;
import com.dienxoaychieu.chat.dtos.admin.moderation.ModerationAlertResponse;
import com.dienxoaychieu.chat.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.entities.BannedWord;
import com.dienxoaychieu.chat.entities.Message;
import com.dienxoaychieu.chat.entities.ModerationAlert;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryAdminModeration;
import com.dienxoaychieu.chat.mappers.user.MessageMapper;
import com.dienxoaychieu.chat.mappers.admin.AdminModerationMapper;
import com.dienxoaychieu.chat.repositories.BannedWordRepository;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import com.dienxoaychieu.chat.repositories.ModerationAlertRepository;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModerationQueryService implements IQueryAdminModeration {

    private final ModerationAlertRepository moderationAlertRepository;
    private final BannedWordRepository bannedWordRepository;
    private final MessageRepository messageRepository;
    private final AdminModerationMapper adminModerationMapper;
    private final MessageMapper messageMapper;

    @Override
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

    @Override
    public ModerationAlertDetailResponse getAlertDetail(Long alertId) {
        ModerationAlert alert = moderationAlertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cảnh báo kiểm duyệt"));

        long priorViolations = moderationAlertRepository.countByOffenderIdAndStatus(
                alert.getOffender().getId(),
                ModerationStatusEnum.CONFIRMED
        );

        List<MessageResponse> contextMessages = Collections.emptyList();
        if (alert.getTargetType() == ModerationTargetTypeEnum.MESSAGE && alert.getRoom() != null) {
            long targetMsgId = alert.getTargetId();
            long fromId = Math.max(1L, targetMsgId - 5);
            long toId = targetMsgId + 5;
            List<Message> rawMessages = messageRepository.findContextMessages(
                    alert.getRoom().getId(), fromId, toId
            );
            contextMessages = rawMessages.stream()
                    .map(messageMapper::toMessageResponse)
                    .toList();
        }

        return adminModerationMapper.toAlertDetailResponse(alert, priorViolations, contextMessages);
    }

    @Override
    public Page<BannedWordResponse> getBannedWords(String keyword, Pageable pageable) {
        Page<BannedWord> wordPage = bannedWordRepository.searchBannedWords(keyword, pageable);
        return adminModerationMapper.toBannedWordResponsePage(wordPage);
    }
}