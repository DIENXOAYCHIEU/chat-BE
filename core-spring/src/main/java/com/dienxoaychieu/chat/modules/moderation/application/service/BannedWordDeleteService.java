package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.BannedWordRepository;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa từ khóa cấm khỏi hệ thống kiểm duyệt
@Service
@RequiredArgsConstructor
public class BannedWordDeleteService implements DeleteUseCase<Void, Long> {

    private final BannedWordRepository bannedWordRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public Void delete(Long wordId) {
        BannedWord word = bannedWordRepository.findById(wordId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy từ khóa cấm"));
        String keyword = word.getKeyword();
        bannedWordRepository.delete(word);
        eventPublisher.publishEvent(new AuditLogEvent("DELETE_BANNED_WORD",
                "BANNED_WORD",
                wordId,
                null,
                "keyword=" + keyword
        ));
        return null;
    }
}
