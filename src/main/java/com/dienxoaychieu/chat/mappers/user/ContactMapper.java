package com.dienxoaychieu.chat.mappers.user;

import com.dienxoaychieu.chat.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContactMapper {

    private final ModelMapper modelMapper;

    public ContactResponse toContactResponse(Contact contact) {
        ContactResponse response = modelMapper.map(contact, ContactResponse.class);

        User target = contact.getContactUser();
        if (target != null) {
            response.setLastActiveAt(target.getLastActiveAt());
            response.setContactUserId(target.getId());
            response.setUsername(target.getUsername());
            response.setPhone(target.getPhone());
            response.setAvatar(target.getAvatar());
        }

        return response;
    }

    public Page<ContactResponse> toContactResponsePage(Page<Contact> contactPage) {
        return contactPage.map(this::toContactResponse);
    }
}
