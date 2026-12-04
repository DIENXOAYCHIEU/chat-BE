package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IQueryRoom {

    Room findEntityById(Long roomId);

    RoomDetail findMemberDetail(Long roomId, Long userId);

    void validateMemberInRoom(Long roomId, Long userId);

    RoomResponse getRoomById(Long roomId);

    Page<RoomResponse> getMyRooms(Pageable pageable);

    Page<RoomResponse> getMyRooms(Pageable pageable, RoomTypeEnum type);

    Page<RoomResponse> searchMyRooms(String keyword, Pageable pageable);

    List<RoomMemberResponse> getRoomMembers(Long roomId);

    List<RoomMemberResponse> getPendingRoomMembers(Long roomId);
}
