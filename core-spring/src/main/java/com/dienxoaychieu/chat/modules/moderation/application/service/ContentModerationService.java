package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.BannedWordRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContentModerationService {

    private final BannedWordRepository bannedWordRepository;
    private final ModerationAlertRepository moderationAlertRepository;

    // Quét từ khóa cấm đồng bộ trước khi lưu tin nhắn; chặn ngay nếu autoBlock = true hoặc trả về từ khóa cần tạo cảnh báo PENDING
    @Transactional(noRollbackFor = BadRequestException.class)
    public Optional<BannedWord> checkBannedWordsSync(String content, User sender, Room room) {
        if (content == null || content.isBlank()) {
            return Optional.empty();
        }
        return checkBannedWordsSync(content, sender, room, bannedWordRepository.findAll());
    }

    @Transactional(noRollbackFor = BadRequestException.class)
    public Optional<BannedWord> checkBannedWordsSync(
            String content,
            User sender,
            Room room,
            List<BannedWord> preloadedWords
    ) {
        if (content == null || content.isBlank() || preloadedWords == null || preloadedWords.isEmpty()) {
            return Optional.empty();
        }

        String normalizedContent = content.toLowerCase(Locale.ROOT);
        BannedWord softMatch = null;

        for (BannedWord word : preloadedWords) {
            if (word.getKeyword() == null || word.getKeyword().isBlank()) {
                continue;
            }
            if (!containsKeyword(normalizedContent, word.getKeyword().toLowerCase(Locale.ROOT))) {
                continue;
            }

            if (word.isAutoBlock()) {
                recordAutoBlockedAttempt(sender, room, word, content);
                throw new BadRequestException("Tin nhắn chứa từ khóa bị cấm và đã bị hệ thống chặn.");
            }
            if (softMatch == null) {
                softMatch = word;
            }
        }

        return Optional.ofNullable(softMatch);
    }

    @Transactional(readOnly = true)
    public List<BannedWord> loadAllBannedWords() {
        return bannedWordRepository.findAll();
    }

    // Tạo cảnh báo kiểm duyệt trạng thái PENDING khi tin nhắn khớp từ khóa cần duyệt thủ công
    @Transactional
    public void createPendingKeywordAlert(Message message, BannedWord matchedWord) {
        if (message == null || matchedWord == null || message.getSender() == null) {
            return;
        }
        ModerationAlert alert = ModerationAlert.builder()
                .targetType(ModerationTargetTypeEnum.MESSAGE)
                .targetId(message.getId())
                .offender(message.getSender())
                .room(message.getRoom())
                .category(matchedWord.getCategory())
                .flaggedContent(message.getContent())
                .aiSummary("Phát hiện từ khóa cần kiểm duyệt: \"" + matchedWord.getKeyword() + "\"")
                .status(ModerationStatusEnum.PENDING)
                .actionTaken(ModerationActionEnum.NONE)
                .build();
        moderationAlertRepository.save(alert);
    }

    // Lưu cảnh báo trong giao dịch riêng để không bị rollback khi ném lỗi chặn tin nhắn
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void recordAutoBlockedAttempt(User sender, Room room, BannedWord word, String content) {
        if (sender == null) {
            return;
        }
        ModerationAlert alert = ModerationAlert.builder()
                .targetType(ModerationTargetTypeEnum.USER)
                .targetId(sender.getId())
                .offender(sender)
                .room(room)
                .category(word.getCategory())
                .flaggedContent(content)
                .aiSummary("Hệ thống tự động chặn tin nhắn chứa từ khóa cấm: \"" + word.getKeyword() + "\"")
                .status(ModerationStatusEnum.CONFIRMED)
                .actionTaken(ModerationActionEnum.DELETE_MESSAGE)
                .build();
        moderationAlertRepository.save(alert);
    }

    private boolean containsKeyword(String normalizedContent, String keyword) {
        if (keyword.contains(" ")) {
            return normalizedContent.contains(keyword);
        }
        Pattern pattern = Pattern.compile("(?i)(?<!\\p{L})" + Pattern.quote(keyword) + "(?!\\p{L})");
        return pattern.matcher(normalizedContent).find();
    }
}
