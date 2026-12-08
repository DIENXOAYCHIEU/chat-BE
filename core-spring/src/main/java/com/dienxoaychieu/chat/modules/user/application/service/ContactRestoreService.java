package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.api.mapper.ContactMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.response.ContactResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.Contact;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.DuplicateResourceException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.RestoreUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khôi phục liên hệ đã xóa mềm trong danh bạ
@Service("contactRestoreService")
@RequiredArgsConstructor
public class ContactRestoreService implements RestoreUseCase<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final UserQueryService baseUserService;
    private final ContactMapper contactMapper;

    // Khôi phục một người liên hệ đã từng xóa mềm trong danh bạ
    @Override
    @Transactional
    public ContactResponse restore(Long targetUserId) {
        User currentUser = baseUserService.getCurrentUser();

        Contact contact = contactRepository.findAnyContact(currentUser.getId(), targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dữ liệu liên hệ để khôi phục"));

        if (contact.getDeletedAt() == null) {
            throw new DuplicateResourceException("Người liên hệ này đang hoạt động, không cần khôi phục");
        }

        contact.setDeletedAt(null);
        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
