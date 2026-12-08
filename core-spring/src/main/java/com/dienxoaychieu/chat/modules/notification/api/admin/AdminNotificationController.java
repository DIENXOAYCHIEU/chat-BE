package com.dienxoaychieu.chat.modules.notification.api.admin;

import com.dienxoaychieu.chat.modules.notification.api.dto.response.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.modules.notification.api.dto.request.AdminNotificationCreateRequest;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.notification.application.service.AdminNotificationQueryService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API tạo, xem lịch sử và thu hồi thông báo hệ thống từ Admin
@RestController
@RequestMapping("/api/v1/admin/notifications")
@PreAuthorize("hasAuthority('ADMIN_PANEL_ACCESS')")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final CreateUseCase<AdminNotificationResponse, AdminNotificationCreateRequest> adminNotificationCreateService;
    private final AdminNotificationQueryService adminNotificationQueryService;
    private final DeleteUseCase<Void, Long> adminRevokeNotificationService;

    // 1. Gửi thông báo hệ thống (cho 1, nhóm hoặc toàn bộ người dùng)
    @PostMapping
    public ResponseEntity<SuccessResponse<AdminNotificationResponse>> broadcastNotification(
            @Valid @RequestBody AdminNotificationCreateRequest request
    ) {
        AdminNotificationResponse response = adminNotificationCreateService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Gửi thông báo hệ thống thành công", response));
    }

    // 2. Xem lịch sử các thông báo hệ thống đã phát hành (kèm tỷ lệ đã đọc)
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<AdminNotificationBroadcastResponse>>> getSentBroadcasts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AdminNotificationBroadcastResponse> broadcasts =
                adminNotificationQueryService.getSentBroadcasts(keyword, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy lịch sử thông báo hệ thống thành công", broadcasts));
    }

    // 3. Thu hồi / Xóa hàng loạt thông báo hệ thống đã gửi nhầm
    @DeleteMapping("/{broadcastId}")
    public ResponseEntity<SuccessResponse<Void>> revokeBroadcastNotification(@PathVariable Long broadcastId) {
        adminRevokeNotificationService.delete(broadcastId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã thu hồi thông báo hệ thống"));
    }
}
