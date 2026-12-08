package com.dienxoaychieu.chat.modules.user.api.mapper;

import com.dienxoaychieu.chat.modules.user.api.dto.response.ContactResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.Contact;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi thực thể Contact sang ContactResponse DTO
@Component
@RequiredArgsConstructor
public class ContactMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi thực thể Contact kèm thông tin người liên hệ sang ContactResponse DTO
    public ContactResponse toContactResponse(Contact contact) {
        if (contact == null) {
            return null;
        }
        ContactResponse response = modelMapper.map(contact, ContactResponse.class);

        User target = contact.getContactUser();
        if (target != null) {
            response.setContactUserId(target.getId());
            response.setUsername(target.getUsername());
            response.setName(target.getName());
            response.setEmail(target.getEmail());
            response.setLastActiveAt(target.getLastActiveAt());
            response.setAvatar(target.getAvatar());
        }

        return response;
    }

    // Chuyển đổi danh sách phân trang Page<Contact> sang Page<ContactResponse>
    public Page<ContactResponse> toContactResponsePage(Page<Contact> contactPage) {
        return contactPage.map(this::toContactResponse);
    }
}
