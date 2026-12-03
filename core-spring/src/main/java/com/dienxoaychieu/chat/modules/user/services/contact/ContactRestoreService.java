package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.common.interfaces.IRestore;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactRestoreService")
@RequiredArgsConstructor
public class ContactRestoreService implements IRestore<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final IBaseUserService baseUserService;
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
