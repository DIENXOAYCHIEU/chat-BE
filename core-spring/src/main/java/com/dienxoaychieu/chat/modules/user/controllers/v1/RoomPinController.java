package com.dienxoaychieu.chat.modules.user.controllers.v1;

import com.dienxoaychieu.chat.core.dtos.SuccessResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.pin.PinnedMessageResponse;
import com.dienxoaychieu.chat.modules.user.services.room.pin.RoomPinService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API ghim, bỏ ghim và xem danh sách tin nhắn đã ghim trong phòng
@RestController
@RequestMapping("/api/v1/rooms/{roomId}/pins")
@RequiredArgsConstructor
public class RoomPinController {

    private final RoomPinService roomPinService;

    // Lấy danh sách tin nhắn đang ghim của phòng chat
    @GetMapping
    public ResponseEntity<SuccessResponse<List<PinnedMessageResponse>>> getPinnedMessages(@PathVariable Long roomId) {
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy danh sách tin nhắn ghim thành công", roomPinService.getPinnedMessages(roomId))
        );
    }

    // Ghim một tin nhắn lên đầu phòng chat
    @PostMapping("/{messageId}")
    public ResponseEntity<SuccessResponse<PinnedMessageResponse>> pinMessage(
            @PathVariable Long roomId,
            @PathVariable Long messageId
    ) {
        PinnedMessageResponse response = roomPinService.pinMessage(roomId, messageId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Ghim tin nhắn thành công", response));
    }

    // Bỏ ghim tin nhắn khỏi phòng chat
    @DeleteMapping("/{messageId}")
    public ResponseEntity<SuccessResponse<Void>> unpinMessage(
            @PathVariable Long roomId,
            @PathVariable Long messageId
    ) {
        roomPinService.unpinMessage(roomId, messageId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã bỏ ghim tin nhắn"));
    }
}
