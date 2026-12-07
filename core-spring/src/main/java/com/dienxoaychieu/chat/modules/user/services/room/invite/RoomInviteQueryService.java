package com.dienxoaychieu.chat.modules.user.services.room.invite;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInvitePreviewResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.user.mappers.RoomInviteMapper;
import com.dienxoaychieu.chat.modules.user.validators.RoomInviteValidator;
import com.dienxoaychieu.chat.modules.user.validators.RoomMemberValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xem trước thông tin nhóm từ mã mời và liệt kê link mời còn hiệu lực
@Service("roomInviteQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomInviteQueryService {

    private final RoomInviteRepository roomInviteRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final RoomMemberValidator roomMemberValidator;
    private final RoomInviteValidator roomInviteValidator;
    private final RoomInviteMapper roomInviteMapper;

    // Tìm thực thể RoomInvite theo mã code và xác thực link vẫn còn hiệu lực cho phòng nhóm
    public RoomInvite findValidGroupInviteByCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BadRequestException("Mã mời không được để trống.");
        }

        RoomInvite invite = roomInviteRepository.findWithRoomByCode(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã mời tham gia phòng."));

        roomInviteValidator.validateUsableGroupInvite(invite);
        return invite;
    }

    // Lấy toàn bộ danh sách link mời của phòng (chỉ dành cho ADMIN phòng)
    public List<RoomInviteResponse> getRoomInvites(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(roomId);

        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền xem danh sách link mời."
        );

        return roomInviteRepository.findAllByRoomIdOrderByCreatedAtDesc(roomId).stream()
                .map(roomInviteMapper::toRoomInviteResponse)
                .toList();
    }

    // Xem trước thông tin phòng và trạng thái tham gia của người dùng hiện tại từ mã mời
    public RoomInvitePreviewResponse previewInviteByCode(String code) {
        User currentUser = baseUserService.getCurrentUser();
        RoomInvite invite = findValidGroupInviteByCode(code);
        Room room = invite.getRoom();

        long memberCount = roomDetailRepository.countByRoomIdAndStatus(room.getId(), MemberStatusEnum.APPROVED);
        MemberStatusEnum currentStatus = roomDetailRepository.findByRoomIdAndUserId(room.getId(), currentUser.getId())
                .map(RoomDetail::getStatus)
                .orElse(null);

        return roomInviteMapper.toRoomInvitePreviewResponse(invite, memberCount, currentStatus);
    }
}
