package com.dienxoaychieu.chat.core.services.message;

import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import com.dienxoaychieu.chat.core.services.realtime.BaseRealtimeService;
import lombok.RequiredArgsConstructor;

// Lớp nền tảng dùng chung để phát các sự kiện realtime liên quan tới tin nhắn phòng chat
@RequiredArgsConstructor
public abstract class BaseMessageRealtimeService<M, T> {

    private final BaseRealtimeService baseRealtimeService;

    // Phát sự kiện có tin nhắn mới tới toàn bộ thành viên đang theo dõi phòng chat
    public void sendNewMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.NEW_MESSAGE, message);
    }

    // Phát sự kiện tin nhắn được chỉnh sửa tới toàn bộ thành viên trong phòng chat
    public void sendUpdatedMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_UPDATED, message);
    }

    // Phát sự kiện tin nhắn bị thu hồi / xóa mềm tới phòng chat
    public void sendDeletedMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_DELETED, message);
    }

    // Phát sự kiện thay đổi cảm xúc tin nhắn tới phòng chat
    public void sendReactionUpdated(Long roomId, Object reactionEvent) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_REACTION_UPDATED, reactionEvent);
    }

    // Phát sự kiện ghim tin nhắn tới phòng chat
    public void sendMessagePinned(Long roomId, Object pinnedPayload) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_PINNED, pinnedPayload);
    }

    // Phát sự kiện bỏ ghim tin nhắn tới phòng chat
    public void sendMessageUnpinned(Long roomId, Object unpinnedPayload) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_UNPINNED, unpinnedPayload);
    }

    // Phát trạng thái bắt đầu hoặc dừng gõ phím (typing) của thành viên trong phòng
    public void sendTypingStatus(Long roomId, boolean isTyping, T payload) {
        String event = isTyping ? RealtimeEvents.TYPING_START : RealtimeEvents.TYPING_STOP;
        sendToRoom(roomId, event, payload);
    }

    // Hàm tiện ích nội bộ dùng chung để broadcast sự kiện tới kênh của một phòng chat
    protected void sendToRoom(Long roomId, String event, Object data) {
        baseRealtimeService.broadcast(RealtimeDestinations.roomMessages(roomId), event, data);
    }
}
