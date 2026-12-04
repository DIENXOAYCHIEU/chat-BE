package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactFavoriteRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.services.contact.ContactQueryService;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật trạng thái yêu thích cho một liên hệ
@Service("contactUpdateIsFavoriteService")
@RequiredArgsConstructor
public class ContactUpdateIsFavoriteService implements IUpdate<ContactResponse, ContactFavoriteRequest> {

    private final ContactRepository contactRepository;
    private final ContactQueryService contactQueryService;
    private final BaseUserService baseUserService;
    private final ContactMapper contactMapper;

    // Cập nhật trạng thái yêu thích cho người liên hệ (từ chối nếu người đó đang bị chặn)
    @Override
    @Transactional
    public ContactResponse update(ContactFavoriteRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), request.getTargetUserId());

        if (contact.isBlocked() && Boolean.TRUE.equals(request.getIsFavorite())) {
            throw new BadRequestException("Không thể thêm người dùng đang bị chặn vào danh sách yêu thích");
        }

        contact.setFavorite(request.getIsFavorite());
        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
