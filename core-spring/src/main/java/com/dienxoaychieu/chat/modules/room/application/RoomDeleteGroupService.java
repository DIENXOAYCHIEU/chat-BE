package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.message.domain.MessageReactionRepository;
import com.dienxoaychieu.chat.modules.message.domain.MessageRepository;
import com.dienxoaychieu.chat.modules.room.api.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.PinnedMessageRepository;
import com.dienxoaychieu.chat.modules.room.domain.Room;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.room.domain.RoomRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.web.interfaces.IDelete;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final UserQueryService userQueryService;
    private final RoomMapper roomMapper;
    private final RoomMemberValidator roomMemberValidator;

    @Override
    @Transactional
    public RoomResponse delete(Long roomId) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(roomId);

        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền giải tán nhóm."
        );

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
