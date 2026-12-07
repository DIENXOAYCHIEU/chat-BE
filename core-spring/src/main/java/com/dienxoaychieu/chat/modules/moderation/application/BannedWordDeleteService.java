package com.dienxoaychieu.chat.modules.moderation.application;

import com.dienxoaychieu.chat.shared.events.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.domain.BannedWord;
import com.dienxoaychieu.chat.modules.moderation.domain.BannedWordRepository;
import com.dienxoaychieu.chat.shared.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.shared.web.interfaces.IDelete;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa từ khóa cấm khỏi hệ thống kiểm duyệt
@Service
@RequiredArgsConstructor
public class BannedWordDeleteService implements IDelete<Void, Long> {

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
