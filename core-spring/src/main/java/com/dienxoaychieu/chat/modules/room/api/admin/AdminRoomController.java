package com.dienxoaychieu.chat.modules.room.api.admin;

import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomDetailResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.AdminRoomLockRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.AdminRoomResponse;
import com.dienxoaychieu.chat.modules.room.application.service.AdminRoomQueryService;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API tra cứu danh sách và chi tiết phòng chat dành cho Admin
@RestController
@RequestMapping("/api/v1/admin/rooms")
@PreAuthorize("hasAuthority('ADMIN_PANEL_ACCESS')")
@RequiredArgsConstructor
public class AdminRoomController {

    private final AdminRoomQueryService adminRoomQueryService;
    private final UpdateUseCase<Void, AdminRoomLockRequest> adminRoomLockService;

    // Lọc và tìm kiếm toàn bộ phòng chat trên hệ thống theo từ khóa, loại phòng, trạng thái khóa, số thành viên
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<AdminRoomResponse>>> getRooms(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RoomTypeEnum type,
            @RequestParam(required = false) Boolean isLocked,
            @RequestParam(required = false) Long minMembers,
            @RequestParam(required = false) Long maxMembers,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<AdminRoomResponse> rooms = adminRoomQueryService.getRooms(
                keyword, type, isLocked, minMembers, maxMembers, pageable
        );
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách phòng chat thành công", rooms));
    }

    // Xem chi tiết một phòng chat (thành viên, số tin nhắn, cảnh báo chờ xử lý)
    @GetMapping("/{roomId}")
    public ResponseEntity<SuccessResponse<AdminRoomDetailResponse>> getRoomDetail(@PathVariable Long roomId) {
        AdminRoomDetailResponse detail = adminRoomQueryService.getRoomDetail(roomId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy chi tiết phòng chat thành công", detail));
    }

    // Khóa hoặc mở khóa phòng chat từ màn hình quản lý phòng
    @PatchMapping("/{roomId}/lock")
    public ResponseEntity<SuccessResponse<Void>> toggleRoomLock(
            @PathVariable Long roomId,
            @Valid @RequestBody AdminRoomLockRequest request
    ) {
        request.setRoomId(roomId);
        adminRoomLockService.update(request);
        String msg = Boolean.TRUE.equals(request.getIsLocked())
                ? "Đã khóa phòng trò chuyện"
                : "Đã mở khóa phòng trò chuyện";
        return ResponseEntity.ok(SuccessResponse.ok(msg));
    }
}
