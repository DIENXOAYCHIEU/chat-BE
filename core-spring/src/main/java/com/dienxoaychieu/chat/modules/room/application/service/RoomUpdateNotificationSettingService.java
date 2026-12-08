package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomNotificationSettingRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Cập nhật cài đặt tắt/bật thông báo của thành viên trong phòng
@Service("roomUpdateNotificationSettingService")
@RequiredArgsConstructor
public class RoomUpdateNotificationSettingService
        implements UpdateUseCase<RoomMemberResponse, RoomNotificationSettingRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService baseUserService;
    private final RoomMapper roomMapper;
    private final RoomMemberValidator roomMemberValidator;

    // Cho phép thành viên tự bật hoặc tắt thông báo tin nhắn của một phòng chat cá nhân/nhóm
    @Override
    @Transactional
    public RoomMemberResponse update(RoomNotificationSettingRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        roomQueryService.findEntityById(request.getRoomId());
        RoomDetail memberDetail = roomQueryService.findMemberDetail(request.getRoomId(), currentUser.getId());

        if (Boolean.TRUE.equals(request.getMuted())) {
            roomMemberValidator.validateFutureExpiry(request.getMutedUntil(), "Thời hạn bật lại thông báo phải ở tương lai.");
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
