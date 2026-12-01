package com.dienxoaychieu.chat.services.admin.moderation;

import com.dienxoaychieu.chat.common.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.common.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.dtos.admin.moderation.ModerationAlertResponse;
import com.dienxoaychieu.chat.dtos.admin.moderation.ModerationResolveRequest;
import com.dienxoaychieu.chat.entities.ModerationAlert;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IValidate;
import com.dienxoaychieu.chat.mappers.admin.AdminModerationMapper;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import com.dienxoaychieu.chat.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import com.dienxoaychieu.chat.repositories.UserRepository;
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
    private final RoomRepository roomRepository;
    private final IQueryUser userQueryService;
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

        User currentAdmin = userQueryService.getCurrentUser();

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
                    messageRepository.findById(alert.getTargetId()).ifPresent(msg -> {
                        msg.setIsDeleted(true);
                        messageRepository.save(msg);
                    });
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
                offender.setRefreshToken(null);
                offender.setRefreshTokenExpiry(null);
                userRepository.save(offender);
            }
            case LOCK_ROOM -> {
                if (alert.getRoom() != null) {
                    Room room = alert.getRoom();
                    room.setLocked(true);
                    room.setLockReason(
                            request.getAdminNote() != null ? request.getAdminNote() : alert.getAiSummary()
                    );
                    roomRepository.save(room);
                }
            }
            case WARN_USER, NONE -> {
            }
        }
    }
}