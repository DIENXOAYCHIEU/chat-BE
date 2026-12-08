package com.dienxoaychieu.chat.modules.room.api.user;

import com.dienxoaychieu.chat.modules.notification.api.dto.request.NotificationRespondRequest;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomMemberApprovalRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateRoleRequest;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API quản lý thành viên, vai trò, duyệt thành viên và phản hồi lời mời nhóm
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomMemberController {

    private final RoomQueryService roomQueryService;
    private final UpdateUseCase<RoomResponse, RoomUpdateMemberRequest> roomAddMemberService;
    private final UpdateUseCase<RoomResponse, RoomUpdateMemberRequest> roomDeleteMemberService;
    private final UpdateUseCase<NotificationResponse, NotificationRespondRequest> roomUpdateMemberService;
    private final UpdateUseCase<RoomMemberResponse, RoomUpdateRoleRequest> roomUpdateRoleService;
    private final UpdateUseCase<RoomMemberResponse, RoomMemberApprovalRequest> roomMemberApprovalService;

    @Qualifier("roomCancelJoinRequestService")
    private final DeleteUseCase<Void, Long> roomCancelJoinRequestService;

    // Lấy danh sách thành viên chính thức của phòng
    @GetMapping("/{roomId}/members")
    public ResponseEntity<SuccessResponse<List<RoomMemberResponse>>> getRoomMembers(@PathVariable Long roomId) {
        List<RoomMemberResponse> members = roomQueryService.getRoomMembers(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách thành viên thành công", members));
    }

    // Lấy danh sách yêu cầu tham gia đang chờ duyệt trong hàng đợi (chỉ dành cho ADMIN)
    @GetMapping("/{roomId}/members/pending")
    public ResponseEntity<SuccessResponse<List<RoomMemberResponse>>> getPendingRoomMembers(@PathVariable Long roomId) {
        List<RoomMemberResponse> pendingMembers = roomQueryService.getPendingRoomMembers(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách chờ duyệt thành công", pendingMembers));
    }

    // Gửi lời mời trực tiếp người dùng vào nhóm
    @PatchMapping("/members/add")
    public ResponseEntity<SuccessResponse<RoomResponse>> addRoomMembers(@Valid @RequestBody RoomUpdateMemberRequest request) {
        RoomResponse updatedRoom = roomAddMemberService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Đã gửi lời mời tham gia nhóm", updatedRoom));
    }

    // Xóa thành viên khỏi nhóm hoặc tự rời nhóm
    @PatchMapping("/members/remove")
    public ResponseEntity<SuccessResponse<RoomResponse>> removeRoomMembers(@Valid @RequestBody RoomUpdateMemberRequest request) {
        RoomResponse updatedRoom = roomDeleteMemberService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật thành viên phòng thành công", updatedRoom));
    }

    // Phản hồi lời mời trực tiếp vào nhóm (chấp nhận hoặc từ chối)
    @PatchMapping("/members/respond")
    public ResponseEntity<SuccessResponse<NotificationResponse>> respondGroupInvite(
            @Valid @RequestBody NotificationRespondRequest request
    ) {
        NotificationResponse response = roomUpdateMemberService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Phản hồi lời mời vào nhóm thành công", response));
    }

    // Duyệt hoặc từ chối yêu cầu tham gia nhóm đang nằm trong hàng đợi (chỉ dành cho ADMIN)
    @PatchMapping("/members/approval")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> approveOrRejectMember(
            @Valid @RequestBody RoomMemberApprovalRequest request
    ) {
        RoomMemberResponse member = roomMemberApprovalService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Xử lý yêu cầu tham gia nhóm thành công", member));
    }

    // Người dùng tự hủy yêu cầu tham gia đang chờ duyệt của chính mình
    @DeleteMapping("/{roomId}/members/pending")
    public ResponseEntity<SuccessResponse<Void>> cancelPendingJoinRequest(@PathVariable Long roomId) {
        roomCancelJoinRequestService.delete(roomId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã hủy yêu cầu tham gia nhóm"));
    }

    // Cập nhật vai trò thành viên trong nhóm
    @PatchMapping("/role")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateMemberRole(
            @Valid @RequestBody RoomUpdateRoleRequest request
    ) {
        RoomMemberResponse updatedMember = roomUpdateRoleService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật vai trò thành viên thành công", updatedMember));
    }
}
