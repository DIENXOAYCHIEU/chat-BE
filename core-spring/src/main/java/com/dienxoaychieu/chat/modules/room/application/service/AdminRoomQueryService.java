package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.room.api.mapper.AdminRoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomDetailResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Truy vấn danh sách và chi tiết phòng chat trong hệ thống quản trị
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminRoomQueryService {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final MessageRepository messageRepository;
    private final ModerationAlertRepository moderationAlertRepository;
    private final RoomQueryService baseRoomService;
    private final AdminRoomMapper adminRoomMapper;

    // Tìm kiếm và lọc toàn bộ phòng chat trên hệ thống theo từ khóa, loại phòng, trạng thái khóa và số thành viên
    public Page<AdminRoomResponse> getRooms(
            String keyword,
            RoomTypeEnum type,
            Boolean isLocked,
            Long minMembers,
            Long maxMembers,
            Pageable pageable
    ) {
        Page<Room> roomPage = roomRepository.adminFilterRooms(
                keyword, type, isLocked, minMembers, maxMembers, pageable
        );
        List<Long> roomIds = roomPage.getContent().stream().map(Room::getId).toList();
        Map<Long, Long> memberCountMap = roomIds.isEmpty()
                ? Collections.emptyMap()
                : roomDetailRepository.countApprovedMembersByRoomIds(roomIds).stream()
                        .collect(Collectors.toMap(
                                row -> ((Number) row[0]).longValue(),
                                row -> ((Number) row[1]).longValue()
                        ));

        return roomPage.map(room ->
                adminRoomMapper.toAdminRoomResponse(room, memberCountMap.getOrDefault(room.getId(), 0L))
        );
    }

    // Lấy chi tiết một phòng chat kèm danh sách thành viên, số lượng tin nhắn và cảnh báo đang chờ xử lý
    public AdminRoomDetailResponse getRoomDetail(Long roomId) {
        Room room = baseRoomService.findEntityById(roomId);
        List<RoomDetail> members = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        long totalMessages = messageRepository.countByRoomId(roomId);
        long pendingAlertsCount = moderationAlertRepository.countByRoomIdAndStatus(
                roomId, ModerationStatusEnum.PENDING
        );

        return adminRoomMapper.toAdminRoomDetailResponse(room, members, totalMessages, pendingAlertsCount);
    }
}
