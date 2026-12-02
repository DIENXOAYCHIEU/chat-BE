package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactCreateService")
@RequiredArgsConstructor
public class ContactCreateService implements ICreate<ContactResponse, ContactCreateRequest> {

    private final ContactRepository contactRepository;
    private final IBaseUserService userQueryService;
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
