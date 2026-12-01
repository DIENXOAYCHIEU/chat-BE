package com.dienxoaychieu.chat.services.user.notification.helper;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.entities.Contact;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.repositories.ContactRepository;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.mappers.user.NotificationMapper;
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

    public void validateFriendRequestEligibility(Long senderId, Long targetUserId) {
        if (senderId.equals(targetUserId)) {
            throw new BadRequestException("Không thể gửi lời mời kết bạn cho chính mình");
        }

        contactRepository.findContact(senderId, targetUserId).ifPresent(contact -> {
            if (contact.isFriend()) {
                throw new DuplicateResourceException("Hai người đã là bạn bè");
            }
            if (contact.isBlocked()) {
                throw new BadRequestException("Bạn đã chặn người dùng này, hãy bỏ chặn trước");
            }
        });

        contactRepository.findContact(targetUserId, senderId).ifPresent(reverseContact -> {
            if (reverseContact.isBlocked()) {
                throw new ForbiddenException("Không thể gửi lời mời kết bạn cho người dùng này");
            }
        });

        notificationRepository.findPendingRequestBetweenUsers(
                senderId, targetUserId,
                NotificationTypeEnum.FRIEND_REQUEST, NotificationStatusEnum.PENDING
        ).ifPresent(n -> {
            throw new DuplicateResourceException("Bạn đã gửi lời mời kết bạn cho người này rồi");
        });

        notificationRepository.findPendingRequestBetweenUsers(
                targetUserId, senderId,
                NotificationTypeEnum.FRIEND_REQUEST, NotificationStatusEnum.PENDING
        ).ifPresent(n -> {
            throw new DuplicateResourceException("Người này đã gửi lời mời kết bạn cho bạn, hãy kiểm tra thông báo");
        });
    }

    public void establishMutualFriendship(User accepter, User originalSender) {
        upsertFriendContact(accepter, originalSender);
        upsertFriendContact(originalSender, accepter);
        sendFriendAcceptedNotification(accepter, originalSender);
    }

    private void upsertFriendContact(User owner, User targetUser) {
        Contact contact = contactRepository.findAnyContact(owner.getId(), targetUser.getId())
                .orElseGet(() -> new Contact(owner, targetUser, targetUser.getName()));

        contact.setFriend(true);
        contact.setBlocked(false);
        contact.setDeletedAt(null);
        if (contact.getNickname() == null || contact.getNickname().isBlank()) {
            contact.setNickname(targetUser.getName());
        }
        contactRepository.save(contact);
    }

    private void sendFriendAcceptedNotification(User accepter, User originalSender) {
        Notification acceptedNoti = Notification.builder()
                .sender(accepter)
                .targetType(NotificationTargetEnum.SPECIFIC)
                .type(NotificationTypeEnum.FRIEND_ACCEPTED)
                .status(NotificationStatusEnum.NONE)
                .title("Chấp nhận kết bạn")
                .content(accepter.getName() + " đã chấp nhận lời mời kết bạn của bạn.")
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
