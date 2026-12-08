package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.message.api.mapper.MessageMapper;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.moderation.application.service.ContentModerationService;
import com.dienxoaychieu.chat.modules.moderation.application.port.AiModerationPort;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationMessageHelper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateLastMsgRequest;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageDispatchHelper {

    private final ContentModerationService contentModerationService;
    private final AiModerationPort aiModerationPort;
    private final NotificationMessageHelper notificationMessageHelper;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;

    private final UpdateUseCase<RoomResponse, RoomUpdateLastMsgRequest> roomUpdateLastMsgService;
    private final UpdateUseCase<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    public MessageResponse dispatchSavedMessage(MessageDispatchContext ctx) {
        handleModeration(ctx);
        updateRoomReadStates(ctx);

        MessageResponse response = messageMapper.toMessageResponse(ctx.savedMessage());
        sendNotificationsAndRealtime(ctx, response);
        return response;
    }

    private void handleModeration(MessageDispatchContext ctx) {
        ctx.softBannedWord().ifPresent(word ->
                contentModerationService.createPendingKeywordAlert(ctx.savedMessage(), word));
        aiModerationPort.enqueueForAiModeration(ctx.savedMessage());
    }

    private void updateRoomReadStates(MessageDispatchContext ctx) {
        Long roomId = ctx.room().getId();
        Long messageId = ctx.savedMessage().getId();

        roomUpdateLastMsgService.update(RoomUpdateLastMsgRequest.builder()
                .roomId(roomId)
                .lastMessageId(messageId)
                .build());

        roomUpdateLastMsgDtService.update(RoomUpdateLastMsgDtRequest.builder()
                .roomId(roomId)
                .userId(ctx.currentUser().getId())
                .lastReadMessageId(messageId)
                .build());
    }

    private void sendNotificationsAndRealtime(MessageDispatchContext ctx, MessageResponse response) {
        notificationMessageHelper.notifyNewMessage(
                ctx.currentUser(),
                ctx.room().getId(),
                ctx.room().getName(),
                ctx.previewText(),
                ctx.roomDetails(),
                ctx.validMentions()
        );
        messageRealtimeHelper.sendNewMessage(ctx.room().getId(), response);
    }
}
