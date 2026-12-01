package com.dienxoaychieu.chat.services.contact.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IRestore;
import com.dienxoaychieu.chat.mappers.user.ContactMapper;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactRestoreService")
@RequiredArgsConstructor
public class ContactRestoreService implements IRestore<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final IQueryUser userQueryService;
    private final ContactMapper contactMapper;

    @Override
    @Transactional
    public ContactResponse restore(Long targetUserId) {
        User currentUser = userQueryService.getCurrentUser();

        Contact contact = contactRepository.findAnyContact(currentUser.getId(), targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dữ liệu liên hệ để khôi phục"));

        if (contact.getDeletedAt() == null) {
            throw new DuplicateResourceException("Người liên hệ này đang hoạt động, không cần khôi phục");
        }

        contact.setDeletedAt(null);
        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
