package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.common.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.common.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IBaseMessageService;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModerationResolveService implements IUpdate<ModerationAlertResponse, ModerationResolveRequest> {

    private final ModerationAlertRepository moderationAlertRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final IBaseUserService baseUserService;
    private final IBaseRoomService baseRoomService;
    private final IBaseMessageService baseMessageService;
    private final AdminModerationMapper adminModerationMapper;

    @Qualifier("adminTargetUserValidator")
    private final IValidate<User> adminTargetUserValidator;

    @Override
    @Transactional
    public ModerationAlertResponse update(ModerationResolveRequest request) {
        if (request.getStatus() == ModerationStatusEnum.PENDING) {
            throw new BadRequestException("Trạng thái xử lý phải là CONFIRMED hoặc DISMISSED");
        }

        ModerationAlert alert = moderationAlertRepository.findById(request.getAlertId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cảnh báo kiểm duyệt"));

        User currentAdmin = baseUserService.getCurrentUser();

        alert.setStatus(request.getStatus());
        alert.setAdminNote(request.getAdminNote());
        alert.setReviewedByAdmin(currentAdmin);
        alert.setReviewedAt(LocalDateTime.now());

        if (request.getStatus() == ModerationStatusEnum.DISMISSED) {
            alert.setActionTaken(ModerationActionEnum.NONE);
        } else {
            alert.setActionTaken(request.getAction());
            applyEnforcementAction(alert, request);
        }

        ModerationAlert saved = moderationAlertRepository.save(alert);
        return adminModerationMapper.toAlertResponse(saved);
    }

    private void applyEnforcementAction(ModerationAlert alert, ModerationResolveRequest request) {
        switch (request.getAction()) {
            case DELETE_MESSAGE -> {
                if (alert.getTargetType() == ModerationTargetTypeEnum.MESSAGE) {
                    messageRepository.findById(alert.getTargetId()).ifPresent(baseMessageService::softDelete);
                }
            }
            case LOCK_USER -> {
                User offender = alert.getOffender();
                adminTargetUserValidator.validate(offender);
                offender.setLocked(true);
                offender.setLockReason(
                        request.getAdminNote() != null ? request.getAdminNote() : alert.getAiSummary()
                );
                offender.setLockedUntil(request.getLockUntil());
                baseUserService.revokeRefreshToken(offender);
                userRepository.save(offender);
            }
            case LOCK_ROOM -> {
                if (alert.getRoom() != null) {
                    String lockReason = request.getAdminNote() != null
                            ? request.getAdminNote()
                            : alert.getAiSummary();
                    baseRoomService.setRoomLock(alert.getRoom(), true, lockReason);
                }
            }
            case WARN_USER, NONE -> {
            }
        }
    }
}