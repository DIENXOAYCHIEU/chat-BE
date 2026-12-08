package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.infrastructure.realtime.events.MessageRealtimeEvents;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimeDestinations;
import lombok.RequiredArgsConstructor;

// Lớp nền tảng dùng chung để phát các sự kiện realtime liên quan tới tin nhắn phòng chat
@RequiredArgsConstructor
public abstract class BaseMessageRealtimeService<M, T> {

    private final BaseRealtimeService baseRealtimeService;

    // Phát sự kiện có tin nhắn mới tới toàn bộ thành viên đang theo dõi phòng chat
    public void sendNewMessage(Long roomId, M message) {
        sendToRoom(roomId, MessageRealtimeEvents.NEW_MESSAGE, message);
    }

    // Phát sự kiện tin nhắn được chỉnh sửa tới toàn bộ thành viên trong phòng chat
    public void sendUpdatedMessage(Long roomId, M message) {
        sendToRoom(roomId, MessageRealtimeEvents.MESSAGE_UPDATED, message);
    }

    // Phát sự kiện tin nhắn bị thu hồi / xóa mềm tới phòng chat
    public void sendDeletedMessage(Long roomId, M message) {
        sendToRoom(roomId, MessageRealtimeEvents.MESSAGE_DELETED, message);
    }

    // Phát sự kiện thay đổi cảm xúc tin nhắn tới phòng chat
    public void sendReactionUpdated(Long roomId, Object reactionEvent) {
        sendToRoom(roomId, MessageRealtimeEvents.MESSAGE_REACTION_UPDATED, reactionEvent);
    }

    // Phát sự kiện ghim tin nhắn tới phòng chat
    public void sendMessagePinned(Long roomId, Object pinnedPayload) {
        sendToRoom(roomId, MessageRealtimeEvents.MESSAGE_PINNED, pinnedPayload);
    }

    // Phát sự kiện bỏ ghim tin nhắn tới phòng chat
    public void sendMessageUnpinned(Long roomId, Object unpinnedPayload) {
        sendToRoom(roomId, MessageRealtimeEvents.MESSAGE_UNPINNED, unpinnedPayload);
    }

    // Phát trạng thái bắt đầu hoặc dừng gõ phím (typing) của thành viên trong phòng
    public void sendTypingStatus(Long roomId, boolean isTyping, T payload) {
        String event = isTyping ? MessageRealtimeEvents.TYPING_START : MessageRealtimeEvents.TYPING_STOP;
        sendToRoom(roomId, event, payload);
    }

    // Hàm tiện ích nội bộ dùng chung để broadcast sự kiện tới kênh của một phòng chat
    protected void sendToRoom(Long roomId, String event, Object data) {
        baseRealtimeService.broadcast(RealtimeDestinations.roomMessages(roomId), event, data);
    }
}
