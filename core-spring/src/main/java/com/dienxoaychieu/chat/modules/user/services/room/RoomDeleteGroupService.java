package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.core.repositories.MessageReactionRepository;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.PinnedMessageRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Giải tán phòng chat nhóm và xóa toàn bộ dữ liệu liên quan
@Service("roomDeleteGroupService")
@RequiredArgsConstructor
public class RoomDeleteGroupService implements IDelete<RoomResponse, Long> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomInviteRepository roomInviteRepository;
    private final MessageRepository messageRepository;
    private final MessageReactionRepository messageReactionRepository;
    private final PinnedMessageRepository pinnedMessageRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService userQueryService;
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

        pinnedMessageRepository.deleteAllByRoomId(roomId);
        messageReactionRepository.deleteAllByRoomId(roomId);
        messageRepository.clearReplyToByRoomId(roomId);
        messageRepository.deleteAllByRoomId(roomId);
        roomInviteRepository.deleteAllByRoomId(roomId);

        roomRepository.delete(room);

        return response;
    }
}
