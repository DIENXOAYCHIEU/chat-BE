package com.dienxoaychieu.chat.validators;

import com.dienxoaychieu.chat.entities.BannedWord;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.repositories.BannedWordRepository;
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