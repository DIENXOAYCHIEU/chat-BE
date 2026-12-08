package com.dienxoaychieu.chat.modules.room.event;

// Sự kiện phát sinh khi danh sách thành viên phòng chat thay đổi (đồng bộ Redis sau khi DB commit)
public record RoomMembersChangedEvent(Long roomId) {
}
