package com.dienxoaychieu.chat.controllers.v1;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.api.SuccessResponse;
import com.dienxoaychieu.chat.dtos.room.*;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IDelete;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final ICreate<RoomResponse, RoomCreateRequest> roomCreateService;
    private final IQueryRoom roomQueryService;

    private final IUpdate<RoomResponse, RoomUpdateNameRequest> roomUpdateNameService;
    private final IUpdate<RoomResponse, RoomUpdateBgRequest> roomUpdateBgService;
    private final IUpdate<RoomResponse, RoomUpdateAvtRequest> roomUpdateAvtService;
    private final IUpdate<RoomMemberResponse, RoomUpdateIsMutedRequest> roomUpdateIsMutedService;
    private final IUpdate<RoomResponse, RoomUpdateMemberRequest> roomUpdateMemberService;
    private final IUpdate<RoomMemberResponse, RoomUpdateRoleRequest> roomUpdateRoleService;
    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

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

    @GetMapping("/{roomId}/members")
    public ResponseEntity<SuccessResponse<List<RoomMemberResponse>>> getRoomMembers(@PathVariable Long roomId) {
        List<RoomMemberResponse> members = roomQueryService.getRoomMembers(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách thành viên thành công", members));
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

    @PatchMapping("/mute")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateRoomMuteStatus(@Valid @RequestBody RoomUpdateIsMutedRequest request) {
        RoomMemberResponse updatedMember = roomUpdateIsMutedService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật trạng thái thông báo thành công", updatedMember));
    }

    @PatchMapping("/members")
    public ResponseEntity<SuccessResponse<RoomResponse>> updateRoomMembers(@Valid @RequestBody RoomUpdateMemberRequest request) {
        RoomResponse updatedRoom = roomUpdateMemberService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật thành viên phòng thành công", updatedRoom));
    }

    @PatchMapping("/role")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateMemberRole(
            @Valid @RequestBody RoomUpdateRoleRequest request
    ) {
        RoomMemberResponse updatedMember = roomUpdateRoleService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật vai trò thành viên thành công", updatedMember));
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<SuccessResponse<RoomResponse>> deleteRoomGroup(@PathVariable Long roomId) {
        RoomResponse deletedRoom = roomDeleteGroupService.delete(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Giải tán nhóm thành công", deletedRoom));
    }

    @PatchMapping("/read")
    public ResponseEntity<SuccessResponse<RoomMemberResponse>> updateLastReadMessage(
            @Valid @RequestBody RoomUpdateLastMsgDtRequest request
    ) {
        RoomMemberResponse updatedMember = roomUpdateLastMsgDtService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật trạng thái đã đọc thành công", updatedMember));
    }
}
