package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.services.contact.ContactQueryService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa mềm liên hệ khỏi danh bạ của người dùng hiện tại
@Service("contactDeleteService")
@RequiredArgsConstructor
public class ContactDeleteService implements IDelete<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final ContactQueryService contactQueryService;
    private final BaseUserService baseUserService;

    // Xóa mềm người liên hệ khỏi danh bạ và đặt lại trạng thái bạn bè/yêu thích
    @Override
    @Transactional
    public ContactResponse delete(Long targetUserId) {
        User currentUser = baseUserService.getCurrentUser();
        Contact contact = contactQueryService.findActiveContact(currentUser.getId(), targetUserId);

        contact.setDeletedAt(LocalDateTime.now());
        contact.setFriend(false);
        contact.setFavorite(false);
        contactRepository.save(contact);

        return null;
    }
}
