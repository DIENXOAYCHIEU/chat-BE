package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.repositories.BannedWordRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageBannedWordValidator implements IValidate<String> {

    private final BannedWordRepository bannedWordRepository;

    @Override
    public void validate(String content) {
        if (content == null || content.isBlank()) {
            return;
        }

        String normalizedContent = content.toLowerCase();
        List<BannedWord> autoBlockWords = bannedWordRepository.findAllByAutoBlockTrue();

        for (BannedWord word : autoBlockWords) {
            if (normalizedContent.contains(word.getKeyword())) {
                throw new BadRequestException("Tin nhắn chứa từ ngữ vi phạm tiêu chuẩn cộng đồng");
            }
        }
    }
}