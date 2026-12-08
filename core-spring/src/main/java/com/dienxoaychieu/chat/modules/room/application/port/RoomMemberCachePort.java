package com.dienxoaychieu.chat.modules.room.application.port;

// Cổng đồng bộ cache danh sách thành viên phòng chat (SOLID DIP)
public interface RoomMemberCachePort {
    void syncRoomMembers(Long roomId);
}
