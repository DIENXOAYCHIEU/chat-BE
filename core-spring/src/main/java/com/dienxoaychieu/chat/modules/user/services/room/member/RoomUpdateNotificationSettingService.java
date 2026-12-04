package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomNotificationSettingRequest;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật cài đặt tắt/bật thông báo của thành viên trong phòng
@Service("roomUpdateNotificationSettingService")
@RequiredArgsConstructor
public class RoomUpdateNotificationSettingService
        implements IUpdate<RoomMemberResponse, RoomNotificationSettingRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService baseUserService;
    private final RoomMapper roomMapper;

    // Cho phép thành viên tự bật hoặc tắt thông báo tin nhắn của một phòng chat cá nhân/nhóm
    @Override
    @Transactional
    public RoomMemberResponse update(RoomNotificationSettingRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        roomQueryService.findEntityById(request.getRoomId());
        RoomDetail memberDetail = roomQueryService.findMemberDetail(request.getRoomId(), currentUser.getId());

        if (Boolean.TRUE.equals(request.getMuted())) {
            if (request.getMutedUntil() != null && request.getMutedUntil().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Thời hạn bật lại thông báo phải ở tương lai.");
            }
            memberDetail.setNotificationsMuted(true);
            memberDetail.setNotificationsMutedUntil(request.getMutedUntil());
        } else {
            memberDetail.setNotificationsMuted(false);
            memberDetail.setNotificationsMutedUntil(null);
        }

        RoomDetail saved = roomDetailRepository.save(memberDetail);
        return roomMapper.toRoomMemberResponse(saved);
    }
}
