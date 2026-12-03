package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.core.interfaces.IBaseMessageRealtimeService;
import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("baseMessageRealtimeService")
@Primary
@RequiredArgsConstructor
public class BaseMessageRealtimeService<M, T> implements IBaseMessageRealtimeService<M, T> {

    private final IBaseRealtimeService baseRealtimeService;

    // Phát sự kiện có tin nhắn mới tới toàn bộ thành viên đang theo dõi phòng chat
    @Override
    public void sendNewMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.NEW_MESSAGE, message);
    }

    // Phát sự kiện tin nhắn bị thu hồi / xóa mềm tới phòng chat
    @Override
    public void sendDeletedMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_DELETED, message);
    }

    // Phát trạng thái bắt đầu hoặc dừng gõ phím (typing) của thành viên trong phòng
    @Override
    public void sendTypingStatus(Long roomId, boolean isTyping, T payload) {
        String event = isTyping ? RealtimeEvents.TYPING_START : RealtimeEvents.TYPING_STOP;
        sendToRoom(roomId, event, payload);
    }

    // Hàm tiện ích nội bộ dùng chung để broadcast sự kiện tới kênh của một phòng chat
    protected void sendToRoom(Long roomId, String event, Object data) {
        baseRealtimeService.broadcast(RealtimeDestinations.roomMessages(roomId), event, data);
    }
}
