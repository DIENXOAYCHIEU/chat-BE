package com.dienxoaychieu.chat.modules.moderation.application.helper;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra tính hợp lệ của báo cáo vi phạm từ người dùng
@Component
@RequiredArgsConstructor
public class ReportValidator {

    private final ModerationAlertRepository moderationAlertRepository;
    private final RoomQueryService baseRoomService;

    public void validateNotDuplicatePending(Long reporterId, ModerationTargetTypeEnum targetType, Long targetId) {
        if (moderationAlertRepository.existsByReportedByIdAndTargetTypeAndTargetIdAndStatus(
                reporterId, targetType, targetId, ModerationStatusEnum.PENDING
        )) {
            throw new DuplicateResourceException("Bạn đã gửi báo cáo cho nội dung này và đang chờ quản trị viên xử lý.");
        }
    }

    public void validateReportableMessage(Message message, User reporter) {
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
    }

    public void validateNotSelfUserReport(Long reporterId, Long targetUserId) {
        if (reporterId.equals(targetUserId)) {
            throw new BadRequestException("Bạn không thể tự báo cáo tài khoản của chính mình.");
        }
    }
}
