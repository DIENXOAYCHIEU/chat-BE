package com.dienxoaychieu.chat.controllers.v1;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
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
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final IQueryNotification notificationQueryService;
    private final ICreate<NotificationResponse, NotificationAdminCreateRequest> notificationAdminCreateService;
    private final ICreate<NotificationResponse, Long> notificationFriendCreateService;
    private final IUpdate<NotificationResponse, NotificationRespondRequest> notificationFriendRespondService;
    private final IUpdate<NotificationResponse, Long> notificationMarkReadService;
    private final IUpdate<Void, Void> notificationMarkAllReadService;
    private final IDelete<Void, Long> notificationDeleteService;
    private final IDelete<Void, Long> notificationFriendCancelService;

    public NotificationController(
            IQueryNotification notificationQueryService,
            ICreate<NotificationResponse, NotificationAdminCreateRequest> notificationAdminCreateService,
            ICreate<NotificationResponse, Long> notificationFriendCreateService,
            IUpdate<NotificationResponse, NotificationRespondRequest> notificationFriendRespondService,
            IUpdate<NotificationResponse, Long> notificationMarkReadService,
            IUpdate<Void, Void> notificationMarkAllReadService,
            @Qualifier("notificationDeleteService") IDelete<Void, Long> notificationDeleteService,
            @Qualifier("notificationFriendCancelService") IDelete<Void, Long> notificationFriendCancelService
    ) {
        this.notificationQueryService = notificationQueryService;
        this.notificationAdminCreateService = notificationAdminCreateService;
        this.notificationFriendCreateService = notificationFriendCreateService;
        this.notificationFriendRespondService = notificationFriendRespondService;
        this.notificationMarkReadService = notificationMarkReadService;
        this.notificationMarkAllReadService = notificationMarkAllReadService;
        this.notificationDeleteService = notificationDeleteService;
        this.notificationFriendCancelService = notificationFriendCancelService;
    }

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

    // 3. Thu hồi lời mời kết bạn đã gửi
    @DeleteMapping("/friend-requests/{targetUserId}")
    public ResponseEntity<SuccessResponse<Void>> cancelFriendRequest(
            @PathVariable Long targetUserId
    ) {
        notificationFriendCancelService.delete(targetUserId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã thu hồi lời mời kết bạn"));
    }

    // 4. Phản hồi lời mời kết bạn (ACCEPTED / REJECTED)
    @PatchMapping("/friend-requests/respond")
    public ResponseEntity<SuccessResponse<NotificationResponse>> respondFriendRequest(
            @Valid @RequestBody NotificationRespondRequest request
    ) {
        NotificationResponse response = notificationFriendRespondService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Phản hồi lời mời kết bạn thành công", response));
    }

    // 5. Lấy danh sách thông báo của người dùng hiện tại (gom chung: tất cả hoặc lọc theo type)
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<NotificationResponse>>> getMyNotifications(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationResponse> notifications = (type != null && !type.isBlank())
                ? notificationQueryService.getMyNotificationsByType(NotificationTypeEnum.fromValue(type), pageable)
                : notificationQueryService.getMyNotifications(pageable);

        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách thông báo thành công", notifications));
    }

    // 7. Lấy danh sách ID người dùng mà tôi đã gửi lời mời kết bạn và đang chờ phản hồi
    @GetMapping("/friend-requests/sent-ids")
    public ResponseEntity<SuccessResponse<List<Long>>> getSentPendingFriendRequestIds() {
        List<Long> recipientIds = notificationQueryService.getSentPendingFriendRequestIds();
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy danh sách lời mời kết bạn đã gửi thành công", recipientIds)
        );
    }

    // 8. Đếm số lượng thông báo chưa đọc
    @GetMapping("/unread-count")
    public ResponseEntity<SuccessResponse<NotificationUnreadCountResponse>> getUnreadCount() {
        NotificationUnreadCountResponse response = notificationQueryService.getUnreadCount();
        return ResponseEntity.ok(SuccessResponse.success("Lấy số thông báo chưa đọc thành công", response));
    }

    // 9. Đánh dấu 1 thông báo là đã đọc
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<SuccessResponse<NotificationResponse>> markAsRead(
            @PathVariable Long notificationId
    ) {
        NotificationResponse response = notificationMarkReadService.update(notificationId);
        return ResponseEntity.ok(SuccessResponse.success("Đã đánh dấu thông báo là đã đọc", response));
    }

    // 10. Đánh dấu tất cả thông báo là đã đọc
    @PatchMapping("/read-all")
    public ResponseEntity<SuccessResponse<Void>> markAllAsRead() {
        notificationMarkAllReadService.update(null);
        return ResponseEntity.ok(SuccessResponse.ok("Đã đánh dấu tất cả thông báo là đã đọc"));
    }

    // 11. Xóa thông báo đối với người dùng hiện tại
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<SuccessResponse<Void>> deleteNotification(
            @PathVariable Long notificationId
    ) {
        notificationDeleteService.delete(notificationId);
        return ResponseEntity.ok(SuccessResponse.ok("Xóa thông báo thành công"));
    }
}
