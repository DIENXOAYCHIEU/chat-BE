package com.dienxoaychieu.chat.modules.user.helpers.report;

import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Xác định người vi phạm, phòng chat và nội dung ngữ cảnh theo đối tượng bị báo cáo
@Component
@RequiredArgsConstructor
public class ReportTargetResolver {

    public record AlertTargetContext(User offender, Room room, String flaggedContent) {}

    private final RoomDetailRepository roomDetailRepository;
    private final BaseUserService baseUserService;
    private final BaseMessageService baseMessageService;
    private final BaseRoomService baseRoomService;

    public AlertTargetContext resolve(User reporter, ModerationTargetTypeEnum targetType, Long targetId) {
        return switch (targetType) {
            case MESSAGE -> resolveMessageTarget(reporter, targetId);
            case USER -> resolveUserTarget(reporter, targetId);
            case ROOM -> resolveRoomTarget(reporter, targetId);
        };
    }

    private AlertTargetContext resolveMessageTarget(User reporter, Long messageId) {
        Message message = baseMessageService.findEntityById(messageId);
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể báo cáo tin nhắn đã bị thu hồi.");
        }
        baseRoomService.validateMemberInRoom(message.getRoom().getId(), reporter.getId());

        User offender = message.getSender();
        if (offender == null) {
            throw new BadRequestException("Không thể báo cáo tin nhắn hệ thống.");
        }
        if (offender.getId().equals(reporter.getId())) {
            throw new BadRequestException("Bạn không thể tự báo cáo tin nhắn của chính mình.");
        }
        String content = message.getContent() != null ? message.getContent() : message.getFileUrl();
        return new AlertTargetContext(offender, message.getRoom(), content);
    }

    private AlertTargetContext resolveUserTarget(User reporter, Long targetUserId) {
        if (reporter.getId().equals(targetUserId)) {
            throw new BadRequestException("Bạn không thể tự báo cáo tài khoản của chính mình.");
        }
        User offender = baseUserService.findById(targetUserId);
        return new AlertTargetContext(offender, null, "@" + offender.getUsername());
    }

    private AlertTargetContext resolveRoomTarget(User reporter, Long roomId) {
        Room room = baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, reporter.getId());

        List<RoomDetail> admins = roomDetailRepository.findAllByRoomIdAndRoleAndStatusWithUser(
                roomId, MemberRoleEnum.ADMIN, MemberStatusEnum.APPROVED
        );
        User offender = admins.stream()
                .map(RoomDetail::getUser)
                .filter(u -> !u.getId().equals(reporter.getId()))
                .findFirst()
                .orElseGet(() -> roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                        .map(RoomDetail::getUser)
                        .filter(u -> !u.getId().equals(reporter.getId()))
                        .findFirst()
                        .orElseThrow(() -> new BadRequestException("Không xác định được đối tượng vi phạm trong phòng.")));

        return new AlertTargetContext(offender, room, room.getName());
    }
}
