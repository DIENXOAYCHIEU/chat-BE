package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactFavoriteRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryContact;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactUpdateIsFavoriteService")
@RequiredArgsConstructor
public class ContactUpdateIsFavoriteService implements IUpdate<ContactResponse, ContactFavoriteRequest> {

    private final ContactRepository contactRepository;
    private final IQueryContact contactQueryService;
    private final IBaseUserService userQueryService;
    private final ContactMapper contactMapper;

    @Override
    @Transactional
    public ContactResponse update(ContactFavoriteRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), request.getTargetUserId());

        if (contact.isBlocked() && Boolean.TRUE.equals(request.getIsFavorite())) {
            throw new BadRequestException("Không thể thêm người dùng đang bị chặn vào danh sách yêu thích");
        }

        contact.setFavorite(request.getIsFavorite());
        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
