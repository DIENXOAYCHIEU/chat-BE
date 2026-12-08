package com.dienxoaychieu.chat.modules.room.api.user;

import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.application.service.MessageQueryService;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Tiếp nhận API tạo, truy vấn, kho tệp đính kèm và giải tán phòng chat
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final CreateUseCase<RoomResponse, RoomCreateRequest> roomCreateService;
    private final RoomQueryService roomQueryService;
    private final MessageQueryService messageQueryService;
    private final DeleteUseCase<RoomResponse, Long> roomDeleteGroupService;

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
