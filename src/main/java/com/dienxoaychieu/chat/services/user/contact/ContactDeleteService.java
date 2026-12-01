package com.dienxoaychieu.chat.services.contact.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IQueryContact;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactDeleteService")
@RequiredArgsConstructor
public class ContactDeleteService implements IDelete<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final IQueryContact contactQueryService;
    private final IQueryUser userQueryService;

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
}
