package com.dienxoaychieu.chat.controllers.v1.admin;

import com.dienxoaychieu.chat.dtos.admin.notification.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.dtos.api.SuccessResponse;
import com.dienxoaychieu.chat.dtos.notification.NotificationAdminCreateRequest;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IQueryAdminNotification;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/notifications")
@PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final ICreate<NotificationResponse, NotificationAdminCreateRequest> notificationAdminCreateService;
    private final IQueryAdminNotification adminNotificationQueryService;
    private final IDelete<Void, Long> adminRevokeNotificationService;

    // 1. Gửi thông báo hệ thống (cho 1, nhóm hoặc toàn bộ người dùng)
    @PostMapping
    public ResponseEntity<SuccessResponse<NotificationResponse>> broadcastNotification(
            @Valid @RequestBody NotificationAdminCreateRequest request
    ) {
        NotificationResponse response = notificationAdminCreateService.create(request);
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