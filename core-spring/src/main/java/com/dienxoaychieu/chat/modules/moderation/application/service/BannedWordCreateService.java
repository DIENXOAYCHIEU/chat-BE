package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.api.mapper.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.moderation.api.dto.request.BannedWordCreateRequest;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.BannedWordResponse;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.BannedWordRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.DuplicateResourceException;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thêm từ khóa cấm mới vào hệ thống kiểm duyệt
@Service
@RequiredArgsConstructor
public class BannedWordCreateService implements CreateUseCase<BannedWordResponse, BannedWordCreateRequest> {

    private final BannedWordRepository bannedWordRepository;
    private final UserQueryService userQueryService;
    private final AdminModerationMapper adminModerationMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public BannedWordResponse create(BannedWordCreateRequest request) {
        String normalized = request.getKeyword().trim().toLowerCase();
        User currentAdmin = userQueryService.getCurrentUser();

        Optional<BannedWord> existingOpt = bannedWordRepository.findRawByKeyword(normalized);
        if (existingOpt.isPresent()) {
            BannedWord existing = existingOpt.get();
            if (existing.getDeletedAt() == null) {
                throw new DuplicateResourceException("Từ khóa '" + normalized + "' đã tồn tại trong danh sách cấm");
            }
            existing.setDeletedAt(null);
            existing.setCategory(request.getCategory());
            existing.setAutoBlock(request.isAutoBlock());
            existing.setCreatedBy(currentAdmin);
            BannedWord restored = bannedWordRepository.save(existing);
            eventPublisher.publishEvent(new AuditLogEvent("CREATE_BANNED_WORD",
                    "BANNED_WORD",
                    restored.getId(),
                    null,
                    "keyword=" + normalized + ", autoBlock=" + request.isAutoBlock()
            ));
            return adminModerationMapper.toBannedWordResponse(restored);
        }

        BannedWord entity = adminModerationMapper.toBannedWordEntity(request, currentAdmin);
        BannedWord saved = bannedWordRepository.save(entity);
        eventPublisher.publishEvent(new AuditLogEvent("CREATE_BANNED_WORD",
                "BANNED_WORD",
                saved.getId(),
                null,
                "keyword=" + normalized + ", autoBlock=" + request.isAutoBlock()
        ));
        return adminModerationMapper.toBannedWordResponse(saved);
    }
}
