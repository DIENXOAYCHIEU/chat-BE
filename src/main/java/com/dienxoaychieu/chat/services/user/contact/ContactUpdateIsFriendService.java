package com.dienxoaychieu.chat.services.contact.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactFriendRequest;
import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryContact;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.ContactMapper;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactUpdateIsFriendService")
@RequiredArgsConstructor
public class ContactUpdateIsFriendService implements IUpdate<ContactResponse, ContactFriendRequest> {

    private final ContactRepository contactRepository;
    private final IQueryContact contactQueryService;
    private final IQueryUser userQueryService;
    private final ContactMapper contactMapper;

    @Override
    @Transactional
    public ContactResponse update(ContactFriendRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), request.getTargetUserId());

        contact.setFriend(request.getIsFriend());
        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
