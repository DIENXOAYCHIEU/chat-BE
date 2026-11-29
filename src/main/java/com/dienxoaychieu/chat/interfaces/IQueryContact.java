package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryContact {

    Page<ContactResponse> getAllContacts(Pageable pageable);

    Page<ContactResponse> getFavoriteFriends(Pageable pageable);

    Page<ContactResponse> getFriends(Pageable pageable);

    Page<ContactResponse> getBlockedContacts(Pageable pageable);

    Page<ContactResponse> searchContacts(String keyword, Pageable pageable);

    ContactResponse getContactDetail(Long targetUserId);

    Contact findActiveContact(Long ownerId, Long targetUserId);
}
