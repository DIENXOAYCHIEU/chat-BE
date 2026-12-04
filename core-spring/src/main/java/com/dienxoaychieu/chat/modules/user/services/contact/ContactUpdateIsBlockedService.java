package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactBlockRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.services.contact.ContactQueryService;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật trạng thái chặn hoặc bỏ chặn một liên hệ
@Service("contactUpdateIsBlockedService")
@RequiredArgsConstructor
public class ContactUpdateIsBlockedService implements IUpdate<ContactResponse, ContactBlockRequest> {

    private final ContactRepository contactRepository;
    private final ContactQueryService contactQueryService;
    private final BaseUserService baseUserService;
    private final ContactMapper contactMapper;

    // Cập nhật trạng thái chặn người liên hệ (tự động gỡ yêu thích nếu chặn)
    @Override
    @Transactional
    public ContactResponse update(ContactBlockRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), request.getTargetUserId());

        contact.setBlocked(request.getIsBlocked());

        if (Boolean.TRUE.equals(request.getIsBlocked())) {
            contact.setFavorite(false);
        }

        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
