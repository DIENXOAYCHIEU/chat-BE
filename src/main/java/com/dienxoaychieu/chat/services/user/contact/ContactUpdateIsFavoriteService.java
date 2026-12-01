package com.dienxoaychieu.chat.services.contact.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactFavoriteRequest;
import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IQueryContact;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.ContactMapper;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactUpdateIsFavoriteService")
@RequiredArgsConstructor
public class ContactUpdateIsFavoriteService implements IUpdate<ContactResponse, ContactFavoriteRequest> {

    private final ContactRepository contactRepository;
    private final IQueryContact contactQueryService;
    private final IQueryUser userQueryService;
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
