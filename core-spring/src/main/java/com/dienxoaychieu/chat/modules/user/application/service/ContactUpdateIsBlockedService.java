package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.api.mapper.ContactMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.request.ContactBlockRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.ContactResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.Contact;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật trạng thái chặn hoặc bỏ chặn một liên hệ
@Service("contactUpdateIsBlockedService")
@RequiredArgsConstructor
public class ContactUpdateIsBlockedService implements UpdateUseCase<ContactResponse, ContactBlockRequest> {

    private final ContactRepository contactRepository;
    private final ContactQueryService contactQueryService;
    private final UserQueryService baseUserService;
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
