package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateIsMutedRequest;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Khóa hoặc mở khóa quyền gửi tin nhắn (mute) của thành viên trong nhóm
@Service("roomUpdateIsMutedService")
@RequiredArgsConstructor
public class RoomUpdateIsMutedService implements IUpdate<RoomMemberResponse, RoomUpdateIsMutedRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService baseUserService;
    private final RoomMapper roomMapper;

    // Khóa hoặc mở khóa quyền nhắn tin của một thành viên trong nhóm chat (chỉ dành cho ADMIN phòng)
    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateIsMutedRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng khóa nhắn tin chỉ áp dụng cho phòng chat nhóm.");
        }

        RoomDetail adminDetail = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());
        if (adminDetail.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException("Chỉ quản trị viên (ADMIN) mới có quyền khóa nhắn tin thành viên.");
        }

        if (currentUser.getId().equals(request.getTargetUserId())) {
            throw new BadRequestException("Bạn không thể tự khóa quyền nhắn tin của chính mình.");
        }

        RoomDetail targetDetail = roomQueryService.findMemberDetail(room.getId(), request.getTargetUserId());
        if (targetDetail.getRole() == MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Không thể khóa quyền nhắn tin của quản trị viên khác.");
        }

        if (Boolean.TRUE.equals(request.getIsMuted())) {
            if (request.getMutedUntil() != null && request.getMutedUntil().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Thời hạn mở khóa phải ở tương lai.");
            }
            targetDetail.setMuted(true);
            targetDetail.setMutedUntil(request.getMutedUntil());
        } else {
            targetDetail.setMuted(false);
            targetDetail.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetDetail);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
