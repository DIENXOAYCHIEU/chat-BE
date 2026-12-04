package com.dienxoaychieu.chat.modules.user.services.report;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.dtos.report.ReportCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.report.ReportResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý tạo báo cáo vi phạm (tin nhắn, người dùng, phòng) vào hàng đợi kiểm duyệt
@Service("reportCreateService")
@RequiredArgsConstructor
public class ReportCreateService implements ICreate<ReportResponse, ReportCreateRequest> {

    private final ModerationAlertRepository moderationAlertRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final BaseUserService baseUserService;
    private final BaseMessageService baseMessageService;
    private final BaseRoomService baseRoomService;

    // Tiếp nhận báo cáo vi phạm từ người dùng và đẩy vào hàng đợi ModerationAlert để Admin xử lý
    @Override
    @Transactional
    public ReportResponse create(ReportCreateRequest request) {
        User reporter = baseUserService.getCurrentUser();

        if (moderationAlertRepository.existsByReportedByIdAndTargetTypeAndTargetIdAndStatus(
                reporter.getId(),
                request.getTargetType(),
                request.getTargetId(),
                ModerationStatusEnum.PENDING
        )) {
            throw new DuplicateResourceException("Bạn đã gửi báo cáo cho nội dung này và đang chờ quản trị viên xử lý.");
        }

        AlertTargetContext targetContext = resolveTarget(reporter, request.getTargetType(), request.getTargetId());
        String reason = request.getReason() != null ? request.getReason().trim() : null;
        String summary = (reason != null && !reason.isEmpty())
                ? "Báo cáo từ người dùng @" + reporter.getUsername() + ": " + reason
                : "Báo cáo từ người dùng @" + reporter.getUsername();

        ModerationAlert alert = ModerationAlert.builder()
                .targetType(request.getTargetType())
                .targetId(request.getTargetId())
                .offender(targetContext.offender())
                .room(targetContext.room())
                .category(request.getCategory())
                .flaggedContent(targetContext.flaggedContent())
                .aiSummary(summary)
                .reportedBy(reporter)
                .reportReason(reason)
                .status(ModerationStatusEnum.PENDING)
                .actionTaken(ModerationActionEnum.NONE)
                .build();

        ModerationAlert saved = moderationAlertRepository.save(alert);

        return ReportResponse.builder()
                .id(saved.getId())
                .targetType(saved.getTargetType())
                .targetId(saved.getTargetId())
                .category(saved.getCategory())
                .reason(saved.getReportReason())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    private AlertTargetContext resolveTarget(User reporter, ModerationTargetTypeEnum targetType, Long targetId) {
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

    private record AlertTargetContext(User offender, Room room, String flaggedContent) {}
}
