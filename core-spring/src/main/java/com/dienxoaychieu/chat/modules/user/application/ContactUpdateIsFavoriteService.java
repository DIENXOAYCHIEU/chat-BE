package com.dienxoaychieu.chat.modules.user.application;

import com.dienxoaychieu.chat.modules.user.api.ContactMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.ContactFavoriteRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.ContactResponse;
import com.dienxoaychieu.chat.modules.user.domain.Contact;
import com.dienxoaychieu.chat.modules.user.domain.ContactRepository;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.exceptions.BadRequestException;
import com.dienxoaychieu.chat.shared.web.interfaces.IUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật trạng thái yêu thích cho một liên hệ
@Service("contactUpdateIsFavoriteService")
@RequiredArgsConstructor
public class ContactUpdateIsFavoriteService implements IUpdate<ContactResponse, ContactFavoriteRequest> {

    private final ContactRepository contactRepository;
    private final ContactQueryService contactQueryService;
    private final UserQueryService baseUserService;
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
