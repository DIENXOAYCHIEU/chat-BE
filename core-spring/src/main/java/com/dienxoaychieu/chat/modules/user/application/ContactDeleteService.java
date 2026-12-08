package com.dienxoaychieu.chat.modules.user.application;

import com.dienxoaychieu.chat.modules.user.api.dto.ContactResponse;
import com.dienxoaychieu.chat.modules.user.domain.model.Contact;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa mềm liên hệ khỏi danh bạ của người dùng hiện tại
@Service("contactDeleteService")
@RequiredArgsConstructor
public class ContactDeleteService implements DeleteUseCase<ContactResponse, Long> {

    private final ContactRepository contactRepository;
    private final ContactQueryService contactQueryService;
    private final UserQueryService baseUserService;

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
