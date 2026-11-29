package com.dienxoaychieu.chat.controllers.v1;

import com.dienxoaychieu.chat.dtos.api.SuccessResponse;
import com.dienxoaychieu.chat.dtos.notification.NotificationAdminCreateRequest;
import com.dienxoaychieu.chat.dtos.notification.NotificationRespondRequest;
import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.dtos.notification.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IQueryNotification;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final IQueryNotification notificationQueryService;
    private final ICreate<NotificationResponse, NotificationAdminCreateRequest> notificationAdminCreateService;
    private final ICreate<NotificationResponse, Long> notificationFriendCreateService;
    private final IUpdate<NotificationResponse, NotificationRespondRequest> notificationFriendRespondService;
    private final IUpdate<NotificationResponse, Long> notificationMarkReadService;
    private final IUpdate<Void, Void> notificationMarkAllReadService;
    private final IDelete<Void, Long> notificationDeleteService;

    // 1. Admin gửi thông báo (cho 1, nhiều hoặc toàn bộ người dùng)
    @PostMapping("/admin")
    public ResponseEntity<SuccessResponse<NotificationResponse>> createAdminNotification(
            @Valid @RequestBody NotificationAdminCreateRequest request
    ) {
        NotificationResponse response = notificationAdminCreateService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Gửi thông báo thành công", response));
    }

    // 2. Gửi lời mời kết bạn (tạo thông báo chờ đối phương xác nhận)
    @PostMapping("/friend-requests/{targetUserId}")
    public ResponseEntity<SuccessResponse<NotificationResponse>> sendFriendRequest(
            @PathVariable Long targetUserId
    ) {
        NotificationResponse response = notificationFriendCreateService.create(targetUserId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Đã gửi lời mời kết bạn", response));
    }

    // 3. Phản hồi lời mời kết bạn (ACCEPTED / REJECTED)
    @PatchMapping("/friend-requests/respond")
    public ResponseEntity<SuccessResponse<NotificationResponse>> respondFriendRequest(
            @Valid @RequestBody NotificationRespondRequest request
    ) {
        NotificationResponse response = notificationFriendRespondService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Phản hồi lời mời kết bạn thành công", response));
    }

    // 4. Lấy danh sách toàn bộ thông báo của người dùng hiện tại
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationResponse> notifications = notificationQueryService.getMyNotifications(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách thông báo thành công", notifications));
    }

    // 5. Lấy danh sách lời mời kết bạn đang chờ xác nhận
    @GetMapping("/friend-requests/pending")
    public ResponseEntity<SuccessResponse<Page<NotificationResponse>>> getPendingFriendRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationResponse> requests = notificationQueryService.getPendingFriendRequests(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách lời mời kết bạn thành công", requests));
    }

    // 6. Đếm số lượng thông báo chưa đọc
    @GetMapping("/unread-count")
    public ResponseEntity<SuccessResponse<NotificationUnreadCountResponse>> getUnreadCount() {
        NotificationUnreadCountResponse response = notificationQueryService.getUnreadCount();
        return ResponseEntity.ok(SuccessResponse.success("Lấy số thông báo chưa đọc thành công", response));
    }

    // 7. Đánh dấu 1 thông báo là đã đọc
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<SuccessResponse<NotificationResponse>> markAsRead(
            @PathVariable Long notificationId
    ) {
        NotificationResponse response = notificationMarkReadService.update(notificationId);
        return ResponseEntity.ok(SuccessResponse.success("Đã đánh dấu thông báo là đã đọc", response));
    }

    // 8. Đánh dấu tất cả thông báo là đã đọc
    @PatchMapping("/read-all")
    public ResponseEntity<SuccessResponse<Void>> markAllAsRead() {
        notificationMarkAllReadService.update(null);
        return ResponseEntity.ok(SuccessResponse.ok("Đã đánh dấu tất cả thông báo là đã đọc"));
    }

    // 9. Xóa thông báo đối với người dùng hiện tại
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<SuccessResponse<Void>> deleteNotification(
            @PathVariable Long notificationId
    ) {
        notificationDeleteService.delete(notificationId);
        return ResponseEntity.ok(SuccessResponse.ok("Xóa thông báo thành công"));
    }
}
