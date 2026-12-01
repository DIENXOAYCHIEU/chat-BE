package com.dienxoaychieu.chat.services.contact.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactCreateRequest;
import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.ContactMapper;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactCreateService")
@RequiredArgsConstructor
public class ContactCreateService implements ICreate<ContactResponse, ContactCreateRequest> {

    private final ContactRepository contactRepository;
    private final IQueryUser userQueryService;
    private final ContactMapper contactMapper;

    @Override
    @Transactional
    public ContactResponse create(ContactCreateRequest request) {
        User owner = userQueryService.getCurrentUser();
        User targetUser = userQueryService.findByPhone(request.getPhone());

        if (owner.getId().equals(targetUser.getId())) {
            throw new BadRequestException("Không thể tự thêm chính mình vào danh bạ");
        }

        String nickname = (request.getNickname() != null && !request.getNickname().isBlank())
            ? request.getNickname().trim()
            : targetUser.getName();

        Optional<Contact> existingOpt = contactRepository.findAnyContact(owner.getId(), targetUser.getId());

        if (existingOpt.isPresent()) {
            Contact existing = existingOpt.get();

            if (existing.getDeletedAt() == null) {
                throw new DuplicateResourceException("Người dùng này đã có trong danh bạ của bạn");
            }

            existing.setDeletedAt(null);
            existing.setNickname(nickname);
            existing.setFriend(false);
            existing.setBlocked(false);
            existing.setFavorite(false);
            return contactMapper.toContactResponse(contactRepository.save(existing));
        }

        Contact contact = new Contact(owner, targetUser, nickname);
        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
