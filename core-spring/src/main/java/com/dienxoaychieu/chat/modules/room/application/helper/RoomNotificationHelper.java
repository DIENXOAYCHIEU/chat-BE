package com.dienxoaychieu.chat.modules.room.application.helper;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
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

    // Gửi lời mời vào nhóm (trạng thái PENDING, mỗi người nhận có 1 Notification riêng để phản hồi độc lập)
    public void sendGroupInvites(Room room, User actor, List<User> invitedUsers) {
        if (invitedUsers == null || invitedUsers.isEmpty()) {
            return;
        }
        List<User> validRecipients = invitedUsers.stream()
                .filter(targetUser -> !targetUser.getId().equals(actor.getId()))
                .toList();
        if (validRecipients.isEmpty()) {
            return;
        }

        String content = actor.getName() + " đã mời bạn tham gia nhóm \"" + getRoomName(room) + "\".";
        List<Notification> notifications = validRecipients.stream()
                .map(ignored -> buildNotification(
                        room.getId(), actor, NotificationTypeEnum.GROUP_INVITE,
                        NotificationStatusEnum.PENDING, "Lời mời vào nhóm", content
                ))
                .toList();
        List<Notification> savedNotifications = notificationRepository.saveAll(notifications);

        List<NotificationRecipient> recipients = new java.util.ArrayList<>(savedNotifications.size());
        for (int i = 0; i < savedNotifications.size(); i++) {
            recipients.add(NotificationRecipient.builder()
                    .notification(savedNotifications.get(i))
                    .recipient(validRecipients.get(i))
                    .build());
        }
        List<NotificationRecipient> savedRecords = recipientRepository.saveAll(recipients);
        pushRealtimeNotifications(savedRecords);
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
                buildNotification(roomId, actor, type, status, title, content)
        );

        List<NotificationRecipient> savedRecords = recipientRepository.saveAll(
                recipients.stream()
                        .map(user -> NotificationRecipient.builder()
                                .notification(savedNotification)
                                .recipient(user)
                                .build())
                        .toList()
        );

        pushRealtimeNotifications(savedRecords);
    }

    private Notification buildNotification(
            Long roomId,
            User actor,
            NotificationTypeEnum type,
            NotificationStatusEnum status,
            String title,
            String content
    ) {
        return Notification.builder()
                .sender(actor)
                .targetType(NotificationTargetEnum.SPECIFIC)
                .type(type)
                .status(status)
                .title(title)
                .content(content)
                .roomId(roomId)
                .build();
    }

    private void pushRealtimeNotifications(List<NotificationRecipient> savedRecords) {
        for (NotificationRecipient record : savedRecords) {
            NotificationResponse response = notificationMapper.toNotificationResponse(record.getNotification(), record);
            realtimeHelper.sendToUser(record.getRecipient().getUsername(), response);
        }
    }

    private String getRoomName(Room room) {
        return (room.getName() != null && !room.getName().isBlank())
                ? room.getName()
                : "nhóm trò chuyện";
    }
}
