package com.dienxoaychieu.chat.services.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IContactQuery;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IUserQuery;
import com.dienxoaychieu.chat.mappers.ContactMapper;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactDeleteService")
@RequiredArgsConstructor
public class ContactDeleteService implements IDelete<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final IContactQuery contactQueryService;
    private final IUserQuery userQueryService;
    private final ContactMapper contactMapper;

    @Override
    @Transactional
    public ContactResponse delete(Long targetUserId) {
        User currentUser = userQueryService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), targetUserId);

        contact.setDeletedAt(LocalDateTime.now());
        contact.setFriend(false);
        contact.setFavorite(false);

        contactRepository.save(contact);
        return null;
    }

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
