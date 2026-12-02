package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryContact;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactDeleteService")
@RequiredArgsConstructor
public class ContactDeleteService implements IDelete<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final IQueryContact contactQueryService;
    private final IBaseUserService userQueryService;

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
