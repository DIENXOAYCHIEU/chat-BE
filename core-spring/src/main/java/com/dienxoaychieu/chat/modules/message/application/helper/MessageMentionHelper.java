package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Lọc danh sách userId được nhắc tên (@mention) hợp lệ theo thành viên phòng chat
@Component
@RequiredArgsConstructor
public class MessageMentionHelper {

    private final RoomDetailRepository roomDetailRepository;

    public List<Long> filterValidMentions(Long roomId, Long senderId, List<Long> requestedMentionIds) {
        if (requestedMentionIds == null || requestedMentionIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<RoomDetail> roomDetails = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        return filterValidMentions(requestedMentionIds, roomDetails, senderId);
    }

    public List<Long> filterValidMentions(
            List<Long> requestedMentionIds,
            List<RoomDetail> roomDetails,
            Long senderId
    ) {
        if (requestedMentionIds == null || requestedMentionIds.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> memberIds = roomDetails.stream()
                .filter(detail -> detail.getUser() != null && !detail.getUser().getId().equals(senderId))
                .map(detail -> detail.getUser().getId())
                .collect(Collectors.toSet());

        return requestedMentionIds.stream()
                .filter(memberIds::contains)
                .distinct()
                .toList();
    }
}
