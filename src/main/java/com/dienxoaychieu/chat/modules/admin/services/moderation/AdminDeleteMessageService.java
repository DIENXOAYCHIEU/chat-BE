package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.interfaces.IBaseMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDeleteMessageService implements IDelete<Void, Long> {

    private final IBaseMessageService baseMessageService;

    @Override
    @Transactional
    public Void delete(Long messageId) {
        baseMessageService.softDeleteById(messageId);
        return null;
    }
}