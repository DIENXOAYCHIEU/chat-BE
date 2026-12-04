package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.BannedWordCreateRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.BannedWordResponse;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import com.dienxoaychieu.chat.core.repositories.BannedWordRepository;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thêm từ khóa cấm mới vào hệ thống kiểm duyệt
@Service
@RequiredArgsConstructor
public class BannedWordCreateService implements ICreate<BannedWordResponse, BannedWordCreateRequest> {

    private final BannedWordRepository bannedWordRepository;
    private final BaseUserService userQueryService;
    private final AdminModerationMapper adminModerationMapper;
    private final AdminAuditLogService adminAuditLogService;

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
            adminAuditLogService.record(
                    AuditActionEnum.CREATE_BANNED_WORD,
                    "BANNED_WORD",
                    restored.getId(),
                    null,
                    "keyword=" + normalized + ", autoBlock=" + request.isAutoBlock()
            );
            return adminModerationMapper.toBannedWordResponse(restored);
        }

        BannedWord entity = adminModerationMapper.toBannedWordEntity(request, currentAdmin);
        BannedWord saved = bannedWordRepository.save(entity);
        adminAuditLogService.record(
                AuditActionEnum.CREATE_BANNED_WORD,
                "BANNED_WORD",
                saved.getId(),
                null,
                "keyword=" + normalized + ", autoBlock=" + request.isAutoBlock()
        );
        return adminModerationMapper.toBannedWordResponse(saved);
    }
}
