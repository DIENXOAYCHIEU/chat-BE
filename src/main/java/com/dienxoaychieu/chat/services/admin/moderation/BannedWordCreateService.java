package com.dienxoaychieu.chat.services.admin.moderation;

import com.dienxoaychieu.chat.dtos.admin.moderation.BannedWordCreateRequest;
import com.dienxoaychieu.chat.dtos.admin.moderation.BannedWordResponse;
import com.dienxoaychieu.chat.entities.BannedWord;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.admin.AdminModerationMapper;
import com.dienxoaychieu.chat.repositories.BannedWordRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BannedWordCreateService implements ICreate<BannedWordResponse, BannedWordCreateRequest> {

    private final BannedWordRepository bannedWordRepository;
    private final IQueryUser userQueryService;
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