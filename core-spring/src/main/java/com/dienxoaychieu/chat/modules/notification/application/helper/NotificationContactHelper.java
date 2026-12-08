package com.dienxoaychieu.chat.modules.notification.application.helper;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.Contact;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationContactHelper {

    private final ContactRepository contactRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    public void establishMutualFriendship(User accepter, User originalSender) {
        Contact accepterContact = prepareFriendContact(accepter, originalSender);
        Contact senderContact = prepareFriendContact(originalSender, accepter);
        contactRepository.saveAll(List.of(accepterContact, senderContact));
        sendFriendAcceptedNotification(accepter, originalSender);
    }

    private Contact prepareFriendContact(User owner, User targetUser) {
        Contact contact = contactRepository.findAnyContact(owner.getId(), targetUser.getId())
                .orElseGet(() -> Contact.builder()
                        .owner(owner)
                        .contactUser(targetUser)
                        .build());

        contact.setFriend(true);
        contact.setBlocked(false);
        contact.setDeletedAt(null);
        return contact;
    }

    private void sendFriendAcceptedNotification(User accepter, User originalSender) {
        Notification acceptedNoti = Notification.builder()
                .sender(accepter)
                .targetType(NotificationTargetEnum.SPECIFIC)
                .type(NotificationTypeEnum.FRIEND_ACCEPTED)
                .status(NotificationStatusEnum.NONE)
                .title("Chấp nhận kết bạn")
                .content(accepter.getDisplayName() + " đã chấp nhận lời mời kết bạn của bạn.")
                .build();

        Notification saved = notificationRepository.save(acceptedNoti);

        NotificationRecipient recipient = NotificationRecipient.builder()
                .notification(saved)
                .recipient(originalSender)
                .build();

        NotificationRecipient savedRecipient = recipientRepository.save(recipient);
        realtimeHelper.sendToUser(
                originalSender.getUsername(),
                notificationMapper.toNotificationResponse(saved, savedRecipient)
        );
    }
}
