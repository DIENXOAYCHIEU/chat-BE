package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomInviteMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInvitePreviewResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomInvite;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomInviteValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Xem trước thông tin nhóm từ mã mời và liệt kê link mời còn hiệu lực
@Service("roomInviteQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomInviteQueryService {

    private final RoomInviteRepository roomInviteRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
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
