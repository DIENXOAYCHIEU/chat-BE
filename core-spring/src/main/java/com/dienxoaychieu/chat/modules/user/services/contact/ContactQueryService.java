package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryContact;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactQueryService implements IQueryContact {

    private final ContactRepository contactRepository;
    private final IBaseUserService userQueryService;
    private final ContactMapper contactMapper;

    @Override
    public Page<ContactResponse> getAllContacts(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Contact> contacts = contactRepository.findAllByOwner(currentUser.getId(), pageable);
        return contactMapper.toContactResponsePage(contacts);
    }

    @Override
    public Page<ContactResponse> getFavoriteFriends(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Contact> favoriteFriends = contactRepository.findFavoriteFriends(currentUser.getId(), pageable);
        return contactMapper.toContactResponsePage(favoriteFriends);
    }

    @Override
    public Page<ContactResponse> getFriends(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Contact> friends = contactRepository.findFriends(currentUser.getId(), pageable);
        return contactMapper.toContactResponsePage(friends);
    }

    @Override
    public Page<ContactResponse> getBlockedContacts(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Contact> blocked = contactRepository.findBlocked(currentUser.getId(), pageable);
        return contactMapper.toContactResponsePage(blocked);
    }

    @Override
    public Page<ContactResponse> searchContacts(String keyword, Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        
        if (keyword == null || keyword.isBlank()) {
            return getAllContacts(pageable);
        }

        Page<Contact> results = contactRepository.search(currentUser.getId(), keyword.trim(), pageable);
        return contactMapper.toContactResponsePage(results);
    }

    @Override
    public ContactResponse getContactDetail(Long targetUserId) {
        User currentUser = userQueryService.getCurrentUser();
        Contact contact = findActiveContact(currentUser.getId(), targetUserId);
        return contactMapper.toContactResponse(contact);
    }

    @Override
    public Contact findActiveContact(Long ownerId, Long targetUserId) {
        return contactRepository.findContact(ownerId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người liên hệ trong danh bạ"));
    }
}
