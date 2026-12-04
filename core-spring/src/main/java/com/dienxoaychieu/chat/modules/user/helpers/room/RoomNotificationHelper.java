package com.dienxoaychieu.chat.modules.user.helpers.room;

import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationRealtimeHelper;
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
        if (invitedUsers == null || invitedUsers.isEmpty()) return;

        String roomName = getRoomName(room);
        for (User targetUser : invitedUsers) {
            if (targetUser.getId().equals(actor.getId())) continue;

            Notification savedNotification = notificationRepository.save(
                    Notification.builder()
                            .sender(actor)
                            .targetType(NotificationTargetEnum.SPECIFIC)
                            .type(NotificationTypeEnum.GROUP_INVITE)
                            .status(NotificationStatusEnum.PENDING)
                            .title("Lời mời vào nhóm")
                            .content(actor.getName() + " đã mời bạn tham gia nhóm \"" + roomName + "\".")
                            .roomId(room.getId())
                            .build()
            );

            NotificationRecipient savedRecord = recipientRepository.save(
                    NotificationRecipient.builder()
                            .notification(savedNotification)
                            .recipient(targetUser)
                            .build()
            );

            NotificationResponse response = notificationMapper.toNotificationResponse(savedNotification, savedRecord);
            realtimeHelper.sendToUser(targetUser.getUsername(), response);
        }
    }

    // Thông báo hệ thống khi bị xóa khỏi nhóm
    public void notifyMembersRemoved(Room room, User actor, List<User> removedUsers) {
        if (removedUsers == null || removedUsers.isEmpty()) return;

        List<User> validRecipients = removedUsers.stream()
                .filter(user -> !user.getId().equals(actor.getId()))
                .toList();
        if (validRecipients.isEmpty()) return;

        Notification savedNotification = notificationRepository.save(
                Notification.builder()
                        .sender(actor)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.SYSTEM)
                        .status(NotificationStatusEnum.NONE)
                        .title("Rời khỏi nhóm")
                        .content(actor.getName() + " đã xóa bạn khỏi nhóm \"" + getRoomName(room) + "\".")
                        .roomId(null)
                        .build()
        );

        List<NotificationRecipient> savedRecords = recipientRepository.saveAll(
                validRecipients.stream()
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

    // Thông báo cho người mời biết đối phương đã chấp nhận vào nhóm
    public void notifyGroupInviteAccepted(Room room, User acceptedUser, User inviter) {
        Notification savedNotification = notificationRepository.save(
                Notification.builder()
                        .sender(acceptedUser)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.SYSTEM)
                        .status(NotificationStatusEnum.NONE)
                        .title("Tham gia nhóm")
                        .content(acceptedUser.getName() + " đã chấp nhận lời mời tham gia nhóm \"" + getRoomName(room) + "\".")
                        .roomId(room.getId())
                        .build()
        );

        NotificationRecipient savedRecord = recipientRepository.save(
                NotificationRecipient.builder()
                        .notification(savedNotification)
                        .recipient(inviter)
                        .build()
        );

        NotificationResponse response = notificationMapper.toNotificationResponse(savedNotification, savedRecord);
        realtimeHelper.sendToUser(inviter.getUsername(), response);
    }

    // Thông báo cho các quản trị viên phòng khi có thành viên gửi yêu cầu tham gia qua link mời
    public void notifyPendingJoinRequest(Room room, User requester, List<User> admins) {
        if (admins == null || admins.isEmpty()) return;

        List<User> validAdmins = admins.stream()
                .filter(admin -> !admin.getId().equals(requester.getId()))
                .toList();
        if (validAdmins.isEmpty()) return;

        String content = requester.getName() + " đã yêu cầu tham gia nhóm \"" + getRoomName(room) + "\" qua link mời.";
        sendSystemNotificationToUsers(room.getId(), requester, validAdmins, "Yêu cầu tham gia nhóm", content);
    }

    // Thông báo kết quả duyệt hoặc từ chối yêu cầu tham gia nhóm cho người dùng
    public void notifyJoinRequestDecision(Room room, User admin, User targetUser, MemberStatusEnum decision) {
        if (targetUser == null) return;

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

    // Tạo và phát thông báo hệ thống đến danh sách người nhận chỉ định
    private void sendSystemNotificationToUsers(
            Long roomId,
            User actor,
            List<User> recipients,
            String title,
            String content
    ) {
        Notification savedNotification = notificationRepository.save(
                Notification.builder()
                        .sender(actor)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.SYSTEM)
                        .status(NotificationStatusEnum.NONE)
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

}
