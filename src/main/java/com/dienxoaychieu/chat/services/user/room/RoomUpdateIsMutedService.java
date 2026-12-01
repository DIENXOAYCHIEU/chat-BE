package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateIsMutedRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service("roomUpdateIsMutedService")
@RequiredArgsConstructor
public class RoomUpdateIsMutedService implements IUpdate<RoomMemberResponse, RoomUpdateIsMutedRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateIsMutedRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng khóa nhắn tin chỉ áp dụng cho phòng chat nhóm.");
        }

        RoomDetail adminDetail = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());
        if (adminDetail.getRole() != MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền khóa nhắn tin thành viên.");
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
            targetDetail.setIsMuted(true);
            targetDetail.setMutedUntil(request.getMutedUntil());
        } else {
            targetDetail.setIsMuted(false);
            targetDetail.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetDetail);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
