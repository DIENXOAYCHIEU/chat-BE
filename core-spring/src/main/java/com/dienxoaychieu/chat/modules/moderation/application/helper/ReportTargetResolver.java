package com.dienxoaychieu.chat.modules.moderation.application.helper;

import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageService;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Xác định người vi phạm, phòng chat và nội dung ngữ cảnh theo đối tượng bị báo cáo
@Component
@RequiredArgsConstructor
public class ReportTargetResolver {

    public record AlertTargetContext(User offender, Room room, String flaggedContent) {}

    private final RoomDetailRepository roomDetailRepository;
    private final UserQueryService baseUserService;
    private final BaseMessageService baseMessageService;
    private final RoomQueryService baseRoomService;
    private final ReportValidator reportValidator;

    public AlertTargetContext resolve(User reporter, ModerationTargetTypeEnum targetType, Long targetId) {
        return switch (targetType) {
            case MESSAGE -> resolveMessageTarget(reporter, targetId);
            case USER -> resolveUserTarget(reporter, targetId);
            case ROOM -> resolveRoomTarget(reporter, targetId);
        };
    }

    private AlertTargetContext resolveMessageTarget(User reporter, Long messageId) {
        Message message = baseMessageService.findEntityById(messageId);
        reportValidator.validateReportableMessage(message, reporter);
        String content = message.getContent() != null ? message.getContent() : message.getFileUrl();
        return new AlertTargetContext(message.getSender(), message.getRoom(), content);
    }

    private AlertTargetContext resolveUserTarget(User reporter, Long targetUserId) {
        reportValidator.validateNotSelfUserReport(reporter.getId(), targetUserId);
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
