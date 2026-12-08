package com.dienxoaychieu.chat.modules.room.api.user;

import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomNotificationSettingRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomReadReceiptRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateApprovalRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateAvtRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateBgRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateIsMutedRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateNameRequest;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// Tiếp nhận API cập nhật giao diện, cấu hình duyệt thành viên, tắt thông báo và trạng thái đọc phòng chat
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomSettingsController {

    private final UserQueryService baseUserService;

    private final UpdateUseCase<RoomResponse, RoomUpdateNameRequest> roomUpdateNameService;
    private final UpdateUseCase<RoomResponse, RoomUpdateBgRequest> roomUpdateBgService;
    private final UpdateUseCase<RoomResponse, RoomUpdateAvtRequest> roomUpdateAvtService;
    private final UpdateUseCase<RoomResponse, RoomUpdateApprovalRequest> roomUpdateApprovalService;
    private final UpdateUseCase<RoomMemberResponse, RoomUpdateIsMutedRequest> roomUpdateIsMutedService;
    private final UpdateUseCase<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    @Qualifier("roomUpdateNotificationSettingService")
    private final UpdateUseCase<RoomMemberResponse, RoomNotificationSettingRequest> roomUpdateNotificationSettingService;

    @PatchMapping("/name")
    public ResponseEntity<SuccessResponse<RoomResponse>> updateRoomName(@Valid @RequestBody RoomUpdateNameRequest request) {
        RoomResponse updatedRoom = roomUpdateNameService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật tên phòng thành công", updatedRoom));
    }

    @PatchMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<RoomResponse>> updateRoomAvatar(
            @RequestParam("roomId") Long roomId,
            @RequestParam("avatar") MultipartFile file
    ) {
        RoomUpdateAvtRequest request = RoomUpdateAvtRequest.builder()
                .roomId(roomId)
                .file(file)
                .build();
        RoomResponse result = roomUpdateAvtService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật ảnh đại diện thành công", result));
    }

    @PatchMapping(value = "/background", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<RoomResponse>> updateRoomBackground(
            @RequestParam("roomId") Long roomId,
            @RequestParam("background") MultipartFile file
    ) {
        RoomUpdateBgRequest request = RoomUpdateBgRequest.builder()
                .roomId(roomId)
                .file(file)
                .build();
        RoomResponse result = roomUpdateBgService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật ảnh bìa thành công", result));
    }

    // Cập nhật cấu hình yêu cầu duyệt thành viên khi tham gia qua link mời
    @PatchMapping("/approval")
    public ResponseEntity<SuccessResponse<RoomResponse>> updateRoomApproval(
            @Valid @RequestBody RoomUpdateApprovalRequest request
    ) {
        RoomResponse updatedRoom = roomUpdateApprovalService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật chế độ duyệt thành viên thành công", updatedRoom));
    }

    @PatchMapping("/mute")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateRoomMuteStatus(
            @Valid @RequestBody RoomUpdateIsMutedRequest request
    ) {
        RoomMemberResponse updatedMember = roomUpdateIsMutedService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật trạng thái thông báo thành công", updatedMember));
    }

    // Người dùng tự bật hoặc tắt thông báo tin nhắn của phòng chat hiện tại
    @PatchMapping("/{roomId}/notifications")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateRoomNotificationSetting(
            @PathVariable Long roomId,
            @Valid @RequestBody RoomNotificationSettingRequest request
    ) {
        request.setRoomId(roomId);
        RoomMemberResponse updatedMember = roomUpdateNotificationSettingService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật cài đặt thông báo phòng thành công", updatedMember));
    }

    // Đánh dấu đã đọc tin nhắn trong phòng và tự động đọc thông báo liên quan
    @PatchMapping("/{roomId}/read")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> markRoomAsRead(
            @PathVariable Long roomId,
            @Valid @RequestBody RoomReadReceiptRequest request
    ) {
        RoomUpdateLastMsgDtRequest updateRequest = RoomUpdateLastMsgDtRequest.builder()
                .roomId(roomId)
                .userId(baseUserService.getCurrentUser().getId())
                .lastReadMessageId(request.getLastReadMessageId())
                .build();
        RoomMemberResponse updated = roomUpdateLastMsgDtService.update(updateRequest);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật trạng thái đã đọc thành công", updated));
    }
}
