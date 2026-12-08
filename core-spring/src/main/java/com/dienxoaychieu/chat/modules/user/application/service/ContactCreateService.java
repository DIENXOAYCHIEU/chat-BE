package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.api.mapper.ContactMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.request.ContactCreateRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.ContactResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.Contact;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.DuplicateResourceException;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tạo liên hệ mới hoặc khôi phục liên hệ đã xóa giữa hai người dùng
@Service("contactCreateService")
@RequiredArgsConstructor
public class ContactCreateService implements CreateUseCase<ContactResponse, ContactCreateRequest> {

    private final ContactRepository contactRepository;
    private final UserQueryService baseUserService;
    private final ContactMapper contactMapper;

    // Thêm người dùng vào danh bạ theo email (hoặc khôi phục nếu từng xóa mềm)
    @Override
    @Transactional
    public ContactResponse create(ContactCreateRequest request) {
        User owner = baseUserService.getCurrentUser();
        User targetUser = baseUserService.findByEmail(request.getEmail().trim());

        if (owner.getId().equals(targetUser.getId())) {
            throw new BadRequestException("Không thể tự thêm chính mình vào danh bạ");
        }

        Optional<Contact> existingOpt = contactRepository.findAnyContact(owner.getId(), targetUser.getId());

        if (existingOpt.isPresent()) {
            Contact existing = existingOpt.get();

            if (existing.getDeletedAt() == null) {
                throw new DuplicateResourceException("Người dùng này đã có trong danh bạ của bạn");
            }

            // Khôi phục bản ghi đã xóa mềm về trạng thái ban đầu
            existing.setDeletedAt(null);
            existing.setFriend(false);
            existing.setBlocked(false);
            existing.setFavorite(false);
            return contactMapper.toContactResponse(contactRepository.save(existing));
        }

        Contact contact = Contact.builder()
                .owner(owner)
                .contactUser(targetUser)
                .build();

        return contactMapper.toContactResponse(contactRepository.save(contact));
    }
}
