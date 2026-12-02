package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.modules.admin.dtos.moderation.BannedWordCreateRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.BannedWordResponse;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import com.dienxoaychieu.chat.core.repositories.BannedWordRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BannedWordCreateService implements ICreate<BannedWordResponse, BannedWordCreateRequest> {

    private final BannedWordRepository bannedWordRepository;
    private final IBaseUserService userQueryService;
    private final AdminModerationMapper adminModerationMapper;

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
            return adminModerationMapper.toBannedWordResponse(bannedWordRepository.save(existing));
        }

        BannedWord entity = adminModerationMapper.toBannedWordEntity(request, currentAdmin);
        return adminModerationMapper.toBannedWordResponse(bannedWordRepository.save(entity));
    }
}