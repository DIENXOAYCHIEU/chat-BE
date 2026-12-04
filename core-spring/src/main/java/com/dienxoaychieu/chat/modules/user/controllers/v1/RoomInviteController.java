package com.dienxoaychieu.chat.modules.user.controllers.v1;

import com.dienxoaychieu.chat.core.dtos.SuccessResponse;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteJoinResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInvitePreviewResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteRevokeRequest;
import com.dienxoaychieu.chat.modules.user.services.room.invite.RoomInviteQueryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API tạo, xem trước, tham gia và thu hồi link mời vào nhóm
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomInviteController {

    private final RoomInviteQueryService roomInviteQueryService;
    private final ICreate<RoomInviteResponse, RoomInviteCreateRequest> roomInviteCreateService;
    private final IDelete<Void, RoomInviteRevokeRequest> roomInviteRevokeService;
    private final ICreate<RoomInviteJoinResponse, String> roomInviteJoinService;

    // Tạo mới link mời công khai cho phòng chat nhóm (chỉ dành cho ADMIN)
    @PostMapping("/{roomId}/invites")
    public ResponseEntity<SuccessResponse<RoomInviteResponse>> createInvite(
            @PathVariable Long roomId,
            @Valid @RequestBody(required = false) RoomInviteCreateRequest request
    ) {
        RoomInviteCreateRequest payload = request != null ? request : new RoomInviteCreateRequest();
        payload.setRoomId(roomId);
        RoomInviteResponse response = roomInviteCreateService.create(payload);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Tạo link mời tham gia nhóm thành công", response));
    }

    // Lấy danh sách link mời hiện có của phòng (chỉ dành cho ADMIN)
    @GetMapping("/{roomId}/invites")
    public ResponseEntity<SuccessResponse<List<RoomInviteResponse>>> getRoomInvites(@PathVariable Long roomId) {
        List<RoomInviteResponse> invites = roomInviteQueryService.getRoomInvites(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách link mời thành công", invites));
    }

    // Thu hồi (vô hiệu hóa) một link mời của phòng (chỉ dành cho ADMIN)
    @DeleteMapping("/{roomId}/invites/{inviteId}")
    public ResponseEntity<SuccessResponse<Void>> revokeInvite(
            @PathVariable Long roomId,
            @PathVariable Long inviteId
    ) {
        roomInviteRevokeService.delete(RoomInviteRevokeRequest.builder()
                .roomId(roomId)
                .inviteId(inviteId)
                .build());
        return ResponseEntity.ok(SuccessResponse.ok("Đã thu hồi link mời tham gia nhóm"));
    }

    // Xem trước thông tin phòng qua mã mời công khai
    @GetMapping("/invites/{code}")
    public ResponseEntity<SuccessResponse<RoomInvitePreviewResponse>> previewInvite(@PathVariable String code) {
        RoomInvitePreviewResponse preview = roomInviteQueryService.previewInviteByCode(code);
        return ResponseEntity.ok(SuccessResponse.success("Lấy thông tin lời mời thành công", preview));
    }

    // Tham gia phòng hoặc gửi yêu cầu vào hàng đợi duyệt thông qua mã mời công khai
    @PostMapping("/invites/{code}/join")
    public ResponseEntity<SuccessResponse<RoomInviteJoinResponse>> joinByInvite(@PathVariable String code) {
        RoomInviteJoinResponse response = roomInviteJoinService.create(code);
        return ResponseEntity.ok(SuccessResponse.success(response.getMessage(), response));
    }
}
