package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.repositories.BannedWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BannedWordDeleteService implements IDelete<Void, Long> {

    private final BannedWordRepository bannedWordRepository;

    @Override
    @Transactional
    public Void delete(Long wordId) {
        BannedWord word = bannedWordRepository.findById(wordId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy từ khóa cấm"));
        bannedWordRepository.delete(word);
        return null;
    }
}