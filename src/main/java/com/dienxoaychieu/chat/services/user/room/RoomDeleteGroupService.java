package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.RoomMapper;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("roomDeleteGroupService")
@RequiredArgsConstructor
public class RoomDeleteGroupService implements IDelete<RoomResponse, Long> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final MessageRepository messageRepository;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse delete(Long roomId) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(roomId);

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Chỉ có thể giải tán đối với phòng chat nhóm.");
        }

        RoomDetail currentMember = roomQueryService.findMemberDetail(roomId, currentUser.getId());
        if (currentMember.getRole() != MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền giải tán nhóm.");
        }

        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        RoomResponse response = roomMapper.toRoomResponse(room, details, currentUser.getId());

        messageRepository.clearReplyToByRoomId(roomId);
        messageRepository.deleteAllByRoomId(roomId);

        roomRepository.delete(room);

        return response;
    }
}
