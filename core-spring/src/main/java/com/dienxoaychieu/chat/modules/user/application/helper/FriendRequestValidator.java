package com.dienxoaychieu.chat.modules.user.application.helper;

import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.DuplicateResourceException;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FriendRequestValidator {

    private final ContactRepository contactRepository;
    private final NotificationRepository notificationRepository;

    public void validateRespondable(Notification notification, NotificationStatusEnum status) {
        if (status != NotificationStatusEnum.ACCEPTED && status != NotificationStatusEnum.REJECTED) {
            throw new BadRequestException("Trạng thái phản hồi không hợp lệ");
        }
        if (notification.getType() != NotificationTypeEnum.FRIEND_REQUEST) {
            throw new BadRequestException("Thông báo này không phải lời mời kết bạn");
        }
        if (notification.getStatus() != NotificationStatusEnum.PENDING) {
            throw new BadRequestException("Lời mời kết bạn này đã được xử lý trước đó");
        }
    }

    public void validateEligibility(Long senderId, Long targetUserId) {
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

        validateNoPendingRequest(senderId, targetUserId, "Bạn đã gửi lời mời kết bạn cho người này rồi");
        validateNoPendingRequest(targetUserId, senderId, "Người này đã gửi lời mời kết bạn cho bạn, hãy kiểm tra thông báo");
    }

    private void validateNoPendingRequest(Long fromUserId, Long toUserId, String errorMessage) {
        notificationRepository.findPendingRequestBetweenUsers(
                fromUserId, toUserId,
                NotificationTypeEnum.FRIEND_REQUEST, NotificationStatusEnum.PENDING
        ).ifPresent(n -> {
            throw new DuplicateResourceException(errorMessage);
        });
    }
}
