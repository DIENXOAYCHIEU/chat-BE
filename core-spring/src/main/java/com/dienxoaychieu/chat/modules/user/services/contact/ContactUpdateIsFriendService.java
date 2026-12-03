package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactFriendRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryContact;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactUpdateIsFriendService")
@RequiredArgsConstructor
public class ContactUpdateIsFriendService implements IUpdate<ContactResponse, ContactFriendRequest> {

    private final ContactRepository contactRepository;
    private final IQueryContact contactQueryService;
    private final IBaseUserService baseUserService;
    private final ContactMapper contactMapper;

    // Cập nhật trạng thái bạn bè với người liên hệ (gỡ yêu thích nếu hủy kết bạn)
    @Override
    @Transactional
    public ContactResponse update(ContactFriendRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), request.getTargetUserId());

        if (contact.isBlocked() && Boolean.TRUE.equals(request.getIsFriend())) {
            throw new BadRequestException("Không thể kết bạn với người dùng đang bị chặn");
        }

        contact.setFriend(request.getIsFriend());

        if (Boolean.FALSE.equals(request.getIsFriend())) {
            contact.setFavorite(false);
        }

        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
