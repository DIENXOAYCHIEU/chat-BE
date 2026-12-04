package com.dienxoaychieu.chat.modules.user.controllers.v1;

import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.dtos.SuccessResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.*;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.*;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.modules.user.services.message.MessageQueryService;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

// Tiếp nhận API tạo, truy vấn, cập nhật thông tin và giải tán phòng chat
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final ICreate<RoomResponse, RoomCreateRequest> roomCreateService;
    private final RoomQueryService roomQueryService;
    private final MessageQueryService messageQueryService;
    private final BaseUserService baseUserService;

    private final IUpdate<RoomResponse, RoomUpdateNameRequest> roomUpdateNameService;
    private final IUpdate<RoomResponse, RoomUpdateBgRequest> roomUpdateBgService;
    private final IUpdate<RoomResponse, RoomUpdateAvtRequest> roomUpdateAvtService;
    private final IUpdate<RoomResponse, RoomUpdateApprovalRequest> roomUpdateApprovalService;
    private final IUpdate<RoomMemberResponse, RoomUpdateIsMutedRequest> roomUpdateIsMutedService;
    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    @Qualifier("roomUpdateNotificationSettingService")
    private final IUpdate<RoomMemberResponse, RoomNotificationSettingRequest> roomUpdateNotificationSettingService;

    private final IDelete<RoomResponse, Long> roomDeleteGroupService;

    @PostMapping
    public ResponseEntity<SuccessResponse<RoomResponse>> createRoom(@Valid @RequestBody RoomCreateRequest request) {
        RoomResponse response = roomCreateService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Tạo phòng trò chuyện thành công", response));
    }

    @GetMapping
    public ResponseEntity<SuccessResponse<Page<RoomResponse>>> getMyRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoomResponse> rooms = roomQueryService.getMyRooms(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách phòng thành công", rooms));
    }

    @GetMapping("/private")
    public ResponseEntity<SuccessResponse<Page<RoomResponse>>> getMyRoomsPrivate(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoomResponse> rooms = roomQueryService.getMyRooms(pageable, RoomTypeEnum.PRIVATE);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách phòng thành công", rooms));
    }

    @GetMapping("/group")
    public ResponseEntity<SuccessResponse<Page<RoomResponse>>> getMyRoomsGroup(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoomResponse> rooms = roomQueryService.getMyRooms(pageable, RoomTypeEnum.GROUP);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách phòng thành công", rooms));
    }

    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<Page<RoomResponse>>> searchMyRooms(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoomResponse> rooms = roomQueryService.searchMyRooms(keyword, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Tìm kiếm phòng thành công", rooms));
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<SuccessResponse<RoomResponse>> getRoomById(@PathVariable Long roomId) {
        RoomResponse room = roomQueryService.getRoomById(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy thông tin phòng thành công", room));
    }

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
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateRoomMuteStatus(@Valid @RequestBody RoomUpdateIsMutedRequest request) {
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

    // Lấy kho Media, Tệp đính kèm hoặc Liên kết trong phòng theo loại (IMAGE, VIDEO, AUDIO, FILE, MEDIA, LINK)
    @GetMapping("/{roomId}/attachments")
    public ResponseEntity<SuccessResponse<Page<MessageResponse>>> getRoomAttachments(
            @PathVariable Long roomId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageResponse> attachments = messageQueryService.getRoomAttachments(roomId, type, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy kho tệp đính kèm thành công", attachments));
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<SuccessResponse<RoomResponse>> deleteRoomGroup(@PathVariable Long roomId) {
        RoomResponse deletedRoom = roomDeleteGroupService.delete(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Giải tán nhóm thành công", deletedRoom));
    }
}
