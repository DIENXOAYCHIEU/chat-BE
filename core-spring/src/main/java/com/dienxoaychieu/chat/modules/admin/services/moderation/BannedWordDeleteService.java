package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.repositories.BannedWordRepository;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa từ khóa cấm khỏi hệ thống kiểm duyệt
@Service
@RequiredArgsConstructor
public class BannedWordDeleteService implements IDelete<Void, Long> {

    private final BannedWordRepository bannedWordRepository;
    private final AdminAuditLogService adminAuditLogService;

    @Override
    @Transactional
    public Void delete(Long wordId) {
        BannedWord word = bannedWordRepository.findById(wordId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy từ khóa cấm"));
        String keyword = word.getKeyword();
        bannedWordRepository.delete(word);
        adminAuditLogService.record(
                AuditActionEnum.DELETE_BANNED_WORD,
                "BANNED_WORD",
                wordId,
                null,
                "keyword=" + keyword
        );
        return null;
    }
}
