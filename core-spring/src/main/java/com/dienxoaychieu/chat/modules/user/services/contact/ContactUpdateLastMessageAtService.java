package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactLastMessageRequest;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contactUpdateLastMessageAtService")
@RequiredArgsConstructor
public class ContactUpdateLastMessageAtService implements IUpdate<Void, ContactLastMessageRequest> {

    private final ContactRepository contactRepository;

    // Cập nhật thời điểm nhắn tin gần nhất giữa hai người dùng nếu đã tồn tại trong danh bạ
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
