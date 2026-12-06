package com.dienxoaychieu.chat.modules.user.helpers.room;

import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Gửi các thông báo hệ thống và lời mời liên quan tới phòng chat nhóm
@Component
@RequiredArgsConstructor
public class RoomNotificationHelper {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Gửi lời mời vào nhóm (trạng thái PENDING, chờ đối phương đồng ý)
    public void sendGroupInvites(Room room, User actor, List<User> invitedUsers) {
        if (invitedUsers == null || invitedUsers.isEmpty()) {
            return;
        }
        String content = actor.getName() + " đã mời bạn tham gia nhóm \"" + getRoomName(room) + "\".";
        for (User targetUser : invitedUsers) {
            if (targetUser.getId().equals(actor.getId())) {
                continue;
            }
            sendNotificationToUsers(
                    room.getId(),
                    actor,
                    List.of(targetUser),
                    NotificationTypeEnum.GROUP_INVITE,
                    NotificationStatusEnum.PENDING,
                    "Lời mời vào nhóm",
                    content
            );
        }
    }

    // Thông báo hệ thống khi bị xóa khỏi nhóm
    public void notifyMembersRemoved(Room room, User actor, List<User> removedUsers) {
        if (removedUsers == null || removedUsers.isEmpty()) {
            return;
        }
        List<User> validRecipients = removedUsers.stream()
                .filter(user -> !user.getId().equals(actor.getId()))
                .toList();
        if (validRecipients.isEmpty()) {
            return;
        }
        sendSystemNotificationToUsers(
                null,
                actor,
                validRecipients,
                "Rời khỏi nhóm",
                actor.getName() + " đã xóa bạn khỏi nhóm \"" + getRoomName(room) + "\"."
        );
    }

    // Thông báo cho người mời biết đối phương đã chấp nhận vào nhóm
    public void notifyGroupInviteAccepted(Room room, User acceptedUser, User inviter) {
        sendSystemNotificationToUsers(
                room.getId(),
                acceptedUser,
                List.of(inviter),
                "Tham gia nhóm",
                acceptedUser.getName() + " đã chấp nhận lời mời tham gia nhóm \"" + getRoomName(room) + "\"."
        );
    }

    // Thông báo cho các quản trị viên phòng khi có thành viên gửi yêu cầu tham gia qua link mời
    public void notifyPendingJoinRequest(Room room, User requester, List<User> admins) {
        if (admins == null || admins.isEmpty()) {
            return;
        }
        List<User> validAdmins = admins.stream()
                .filter(admin -> !admin.getId().equals(requester.getId()))
                .toList();
        if (validAdmins.isEmpty()) {
            return;
        }
        String content = requester.getName() + " đã yêu cầu tham gia nhóm \"" + getRoomName(room) + "\" qua link mời.";
        sendSystemNotificationToUsers(room.getId(), requester, validAdmins, "Yêu cầu tham gia nhóm", content);
    }

    // Thông báo kết quả duyệt hoặc từ chối yêu cầu tham gia nhóm cho người dùng
    public void notifyJoinRequestDecision(Room room, User admin, User targetUser, MemberStatusEnum decision) {
        if (targetUser == null) {
            return;
        }
        boolean approved = decision == MemberStatusEnum.APPROVED;
        String title = approved ? "Yêu cầu tham gia được chấp nhận" : "Yêu cầu tham gia bị từ chối";
        String content = approved
                ? "Bạn đã được quản trị viên duyệt tham gia nhóm \"" + getRoomName(room) + "\"."
                : "Yêu cầu tham gia nhóm \"" + getRoomName(room) + "\" của bạn đã bị từ chối.";

        sendSystemNotificationToUsers(
                approved ? room.getId() : null,
                admin,
                List.of(targetUser),
                title,
                content
        );
    }

    private void sendSystemNotificationToUsers(
            Long roomId,
            User actor,
            List<User> recipients,
            String title,
            String content
    ) {
        sendNotificationToUsers(
                roomId,
                actor,
                recipients,
                NotificationTypeEnum.SYSTEM,
                NotificationStatusEnum.NONE,
                title,
                content
        );
    }

    private void sendNotificationToUsers(
            Long roomId,
            User actor,
            List<User> recipients,
            NotificationTypeEnum type,
            NotificationStatusEnum status,
            String title,
            String content
    ) {
        Notification savedNotification = notificationRepository.save(
                Notification.builder()
                        .sender(actor)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(type)
                        .status(status)
                        .title(title)
                        .content(content)
                        .roomId(roomId)
                        .build()
        );

        List<NotificationRecipient> savedRecords = recipientRepository.saveAll(
                recipients.stream()
                        .map(user -> NotificationRecipient.builder()
                                .notification(savedNotification)
                                .recipient(user)
                                .build())
                        .toList()
        );

        for (NotificationRecipient record : savedRecords) {
            NotificationResponse response = notificationMapper.toNotificationResponse(savedNotification, record);
            realtimeHelper.sendToUser(record.getRecipient().getUsername(), response);
        }
    }

    private String getRoomName(Room room) {
        return (room.getName() != null && !room.getName().isBlank())
                ? room.getName()
                : "nhóm trò chuyện";
    }
}
