package com.dienxoaychieu.chat.services.admin.moderation;

import com.dienxoaychieu.chat.entities.BannedWord;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.repositories.BannedWordRepository;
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