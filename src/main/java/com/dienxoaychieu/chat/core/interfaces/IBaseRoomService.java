package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;

public interface IBaseRoomService {
    Room findEntityById(Long roomId);

    RoomDetail findMemberDetail(Long roomId, Long userId);

    void validateMemberInRoom(Long roomId, Long userId);

    void setRoomLock(Room room, boolean locked, String reason);
}
