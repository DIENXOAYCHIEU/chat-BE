package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.interfaces.IBaseMessageService;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.services.message.helper.MessageRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service("messageDeleteService")
@RequiredArgsConstructor
public class MessageDeleteService implements IDelete<MessageResponse, Long> {

    private static final long RECALL_TIME_LIMIT_MINUTES = 15; // Giới hạn 15 phút

    private final IBaseMessageService baseMessageService;
    private final IBaseRoomService baseRoomService;
    private final IBaseUserService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;

    @Override
    @Transactional
    public MessageResponse delete(Long messageId) {
        User currentUser = baseUserService.getCurrentUser();
        Message message = baseMessageService.findEntityById(messageId);
        RoomDetail memberDetail = baseRoomService.findMemberDetail(message.getRoom().getId(), currentUser.getId());

        if (message.isDeleted()) {
            throw new BadRequestException("Tin nhắn này đã được thu hồi trước đó.");
        }

        boolean isSender = message.getSender() != null && message.getSender().getId().equals(currentUser.getId());
        boolean isRoomAdmin = memberDetail.getRole() == MemberRoleEnum.ADMIN;

        if (!isSender && !isRoomAdmin) {
            throw new ForbiddenException("Bạn không có quyền thu hồi tin nhắn này.");
        }

        // Kiểm tra giới hạn thời gian thu hồi (áp dụng cho người gửi, Admin vẫn có quyền xóa bất kỳ lúc nào)
        if (!isRoomAdmin && isRecallTimeExpired(message.getCreatedAt())) {
            throw new BadRequestException("Đã quá thời gian " + RECALL_TIME_LIMIT_MINUTES + " phút để thu hồi tin nhắn.");
        }

        Message deletedMessage = baseMessageService.softDelete(message);
        MessageResponse response = messageMapper.toMessageResponse(deletedMessage);

        messageRealtimeHelper.sendDeletedMessage(message.getRoom().getId(), response);
        return response;
    }

    private boolean isRecallTimeExpired(LocalDateTime createdAt) {
        if (createdAt == null) {
            return false;
        }
        return Duration.between(createdAt, LocalDateTime.now()).toMinutes() >= RECALL_TIME_LIMIT_MINUTES;
    }
}
