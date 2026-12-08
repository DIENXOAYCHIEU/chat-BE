package com.dienxoaychieu.chat.modules.user.api.user;

import com.dienxoaychieu.chat.modules.user.api.dto.response.UserPresenceResponse;
import com.dienxoaychieu.chat.modules.user.application.service.PresenceQueryService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API kiểm tra trạng thái trực tuyến (online/lastSeen) của thành viên
@RestController
@RequestMapping("/api/v1/presence")
@RequiredArgsConstructor
public class PresenceController {

    private final PresenceQueryService presenceQueryService;

    // Lấy trạng thái online và thời điểm hoạt động gần nhất của một người dùng
    @GetMapping("/users/{userId}")
    public ResponseEntity<SuccessResponse<UserPresenceResponse>> getUserPresence(@PathVariable Long userId) {
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy trạng thái hoạt động thành công", presenceQueryService.getUserPresence(userId))
        );
    }

    // Lấy trạng thái online và last seen hàng loạt theo danh sách userIds
    @GetMapping("/users")
    public ResponseEntity<SuccessResponse<List<UserPresenceResponse>>> getUsersPresence(
            @RequestParam List<Long> userIds
    ) {
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy trạng thái hoạt động thành công", presenceQueryService.getUsersPresence(userIds))
        );
    }

    // Lấy trạng thái hoạt động của tất cả thành viên trong một phòng chat
    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<SuccessResponse<List<UserPresenceResponse>>> getRoomMembersPresence(
            @PathVariable Long roomId
    ) {
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy trạng thái thành viên phòng thành công", presenceQueryService.getRoomMembersPresence(roomId))
        );
    }

    // Lấy trạng thái hoạt động của danh sách bạn bè
    @GetMapping("/friends")
    public ResponseEntity<SuccessResponse<List<UserPresenceResponse>>> getFriendsPresence() {
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy trạng thái bạn bè thành công", presenceQueryService.getFriendsPresence())
        );
    }
}
