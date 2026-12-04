package com.dienxoaychieu.chat.modules.user.helpers.notification;

import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Đồng bộ danh bạ và tạo phòng chat 1-1 khi kết bạn được chấp nhận
@Component
@RequiredArgsConstructor
public class NotificationContactHelper {

    private final ContactRepository contactRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Kiểm tra điều kiện hợp lệ trước khi gửi lời mời kết bạn (không tự gửi, chưa là bạn, không chặn, chưa có lời mời chờ)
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

    // Thiết lập quan hệ bạn bè 2 chiều trong danh bạ và gửi thông báo đã chấp nhận kết bạn
    public void establishMutualFriendship(User accepter, User originalSender) {
        upsertFriendContact(accepter, originalSender);
        upsertFriendContact(originalSender, accepter);
        sendFriendAcceptedNotification(accepter, originalSender);
    }

    // Tạo mới hoặc khôi phục bản ghi danh bạ sang trạng thái bạn bè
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

    // Tạo thông báo chấp nhận kết bạn và đẩy realtime tới người gửi lời mời ban đầu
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
