package com.dienxoaychieu.chat.modules.user.helpers.notification;

import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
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
        upsertFriendContact(accepter, originalSender);
        upsertFriendContact(originalSender, accepter);
        sendFriendAcceptedNotification(accepter, originalSender);
    }

    private void upsertFriendContact(User owner, User targetUser) {
        Contact contact = contactRepository.findAnyContact(owner.getId(), targetUser.getId())
                .orElseGet(() -> Contact.builder()
                        .owner(owner)
                        .contactUser(targetUser)
                        .build());

        contact.setFriend(true);
        contact.setBlocked(false);
        contact.setDeletedAt(null);
        contactRepository.save(contact);
    }

    private void sendFriendAcceptedNotification(User accepter, User originalSender) {
        String accepterName = (accepter.getName() != null && !accepter.getName().isBlank())
                ? accepter.getName()
                : accepter.getUsername();

        Notification acceptedNoti = Notification.builder()
                .sender(accepter)
                .targetType(NotificationTargetEnum.SPECIFIC)
                .type(NotificationTypeEnum.FRIEND_ACCEPTED)
                .status(NotificationStatusEnum.NONE)
                .title("Chấp nhận kết bạn")
                .content(accepterName + " đã chấp nhận lời mời kết bạn của bạn.")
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
