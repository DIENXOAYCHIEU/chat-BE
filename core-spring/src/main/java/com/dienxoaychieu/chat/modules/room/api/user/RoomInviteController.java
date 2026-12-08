package com.dienxoaychieu.chat.modules.room.api.user;

import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomInviteCreateRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInviteJoinResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInvitePreviewResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomInviteRevokeRequest;
import com.dienxoaychieu.chat.modules.room.application.service.RoomInviteQueryService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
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
    private final CreateUseCase<RoomInviteResponse, RoomInviteCreateRequest> roomInviteCreateService;
    private final DeleteUseCase<Void, RoomInviteRevokeRequest> roomInviteRevokeService;
    private final CreateUseCase<RoomInviteJoinResponse, String> roomInviteJoinService;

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
