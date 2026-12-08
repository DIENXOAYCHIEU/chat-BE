package com.dienxoaychieu.chat.modules.moderation.api.mapper;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.request.BannedWordCreateRequest;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.BannedWordResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertDetailResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi cảnh báo vi phạm, tin nhắn kiểm duyệt và từ khóa cấm sang DTO
@Component
@RequiredArgsConstructor
public class AdminModerationMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi thực thể cảnh báo vi phạm sang ModerationAlertResponse DTO
    public ModerationAlertResponse toAlertResponse(ModerationAlert alert) {
        if (alert == null) {
            return null;
        }
        ModerationAlertResponse response = modelMapper.map(alert, ModerationAlertResponse.class);

        User offender = alert.getOffender();
        if (offender != null) {
            response.setOffenderUserId(offender.getId());
            response.setOffenderUsername(offender.getUsername());
        }

        Room room = alert.getRoom();
        if (room != null) {
            response.setRoomId(room.getId());
            response.setRoomName(room.getName());
        }

        User reviewer = alert.getReviewedByAdmin();
        if (reviewer != null) {
            response.setReviewedByAdminId(reviewer.getId());
        }

        User reporter = alert.getReportedBy();
        if (reporter != null) {
            response.setReportedByUserId(reporter.getId());
            response.setReportedByUsername(reporter.getUsername());
        }

        return response;
    }

    // Chuyển đổi tin nhắn sang DTO phục vụ kiểm duyệt (ẩn nội dung nếu đã bị thu hồi)
    public AdminModerationMessageResponse toModerationMessageResponse(Message message) {
        if (message == null) {
            return null;
        }

        AdminModerationMessageResponse response = modelMapper.map(message, AdminModerationMessageResponse.class);
        if (message.getRoom() != null) {
            response.setRoomId(message.getRoom().getId());
        }

        User sender = message.getSender();
        if (sender != null) {
            String displayName = (sender.getName() != null && !sender.getName().isBlank())
                    ? sender.getName()
                    : sender.getUsername();
            response.setSenderId(sender.getId());
            response.setSenderName(displayName);
            response.setSenderAvatar(sender.getAvatar());
        } else {
            response.setSenderName(AppConstants.SYSTEM_SENDER_NAME);
        }

        Message replyTo = message.getReplyTo();
        if (replyTo != null) {
            response.setReplyToId(replyTo.getId());
            response.setReplyToContent(
                    replyTo.isDeleted()
                            ? "Tin nhắn đã bị thu hồi"
                            : replyTo.getContent()
            );
        }

        if (message.isDeleted()) {
            response.setContent("Tin nhắn đã bị thu hồi");
            response.setFileUrl(null);
        }

        return response;
    }

    // Chuyển đổi chi tiết cảnh báo vi phạm kèm số lần vi phạm trước đó và tin nhắn ngữ cảnh xung quanh
    public ModerationAlertDetailResponse toAlertDetailResponse(
            ModerationAlert alert,
            long offenderPriorViolations,
            List<AdminModerationMessageResponse> surroundingMessages
    ) {
        if (alert == null) {
            return null;
        }
        return ModerationAlertDetailResponse.builder()
                .alert(toAlertResponse(alert))
                .offenderPriorViolations(offenderPriorViolations)
                .adminNote(alert.getAdminNote())
                .surroundingMessages(
                        surroundingMessages != null ? surroundingMessages : Collections.emptyList()
                )
                .build();
    }

    // Chuyển đổi danh sách phân trang Page<ModerationAlert> sang Page<ModerationAlertResponse>
    public Page<ModerationAlertResponse> toAlertResponsePage(Page<ModerationAlert> alertPage) {
        return alertPage.map(this::toAlertResponse);
    }

    // Chuyển đổi BannedWordCreateRequest sang thực thể BannedWord mới
    public BannedWord toBannedWordEntity(BannedWordCreateRequest request, User creator) {
        BannedWord entity = new BannedWord();
        entity.setKeyword(request.getKeyword().trim().toLowerCase());
        entity.setCategory(request.getCategory());
        entity.setAutoBlock(request.isAutoBlock());
        entity.setCreatedBy(creator);
        return entity;
    }

    // Chuyển đổi thực thể BannedWord sang BannedWordResponse DTO
    public BannedWordResponse toBannedWordResponse(BannedWord bannedWord) {
        if (bannedWord == null) {
            return null;
        }
        BannedWordResponse response = modelMapper.map(bannedWord, BannedWordResponse.class);
        if (bannedWord.getCreatedBy() != null) {
            response.setCreatedByUsername(bannedWord.getCreatedBy().getUsername());
        }
        return response;
    }

    // Chuyển đổi danh sách phân trang Page<BannedWord> sang Page<BannedWordResponse>
    public Page<BannedWordResponse> toBannedWordResponsePage(Page<BannedWord> wordPage) {
        return wordPage.map(this::toBannedWordResponse);
    }
}
