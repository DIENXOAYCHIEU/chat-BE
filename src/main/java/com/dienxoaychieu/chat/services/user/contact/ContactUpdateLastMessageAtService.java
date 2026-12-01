package com.dienxoaychieu.chat.services.contact.contact;

import com.dienxoaychieu.chat.dtos.contact.ContactLastMessageRequest;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactUpdateLastMessageAtService")
@RequiredArgsConstructor
public class ContactUpdateLastMessageAtService implements IUpdate<Void, ContactLastMessageRequest> {

    private final ContactRepository contactRepository;

    @Override
    @Transactional
    public Void update(ContactLastMessageRequest request) {
        LocalDateTime time = request.getLastMessageAt() != null
                ? request.getLastMessageAt()
                : LocalDateTime.now();

        contactRepository.findContact(request.getOwnerId(), request.getTargetUserId())
                .ifPresent(contact -> {
                    contact.setLastMessageAt(time);
                    contactRepository.save(contact);
                });

        return null;
    }
}
