package com.dienxoaychieu.chat.modules.notification.api.user;

import com.dienxoaychieu.chat.modules.notification.api.dto.request.NotificationRespondRequest;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.modules.notification.application.service.NotificationQueryService;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API xem thông báo, đánh dấu đã đọc và xử lý lời mời kết bạn
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationQueryService notificationQueryService;
    private final CreateUseCase<NotificationResponse, Long> notificationFriendCreateService;
    private final UpdateUseCase<NotificationResponse, NotificationRespondRequest> notificationFriendRespondService;
    private final UpdateUseCase<NotificationResponse, Long> notificationMarkReadService;
    private final UpdateUseCase<Void, Void> notificationMarkAllReadService;

    @Qualifier("notificationDeleteService")
    private final DeleteUseCase<Void, Long> notificationDeleteService;

    @Qualifier("notificationFriendCancelService")
    private final DeleteUseCase<Void, Long> notificationFriendCancelService;

    // 1. Gửi lời mời kết bạn (tạo thông báo chờ đối phương xác nhận)
    @PostMapping("/friend-requests/{targetUserId}")
    public ResponseEntity<SuccessResponse<NotificationResponse>> sendFriendRequest(
            @PathVariable Long targetUserId
    ) {
        NotificationResponse response = notificationFriendCreateService.create(targetUserId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Đã gửi lời mời kết bạn", response));
    }

    // 2. Thu hồi lời mời kết bạn đã gửi
    @DeleteMapping("/friend-requests/{targetUserId}")
    public ResponseEntity<SuccessResponse<Void>> cancelFriendRequest(
            @PathVariable Long targetUserId
    ) {
        notificationFriendCancelService.delete(targetUserId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã thu hồi lời mời kết bạn"));
    }

    // 3. Phản hồi lời mời kết bạn (ACCEPTED / REJECTED)
    @PatchMapping("/friend-requests/respond")
    public ResponseEntity<SuccessResponse<NotificationResponse>> respondFriendRequest(
            @Valid @RequestBody NotificationRespondRequest request
    ) {
        NotificationResponse response = notificationFriendRespondService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Phản hồi lời mời kết bạn thành công", response));
    }

    // 4. Lấy danh sách thông báo của người dùng hiện tại (gom chung: tất cả hoặc lọc theo type)
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<NotificationResponse>>> getMyNotifications(
            @RequestParam(required = false) NotificationTypeEnum type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationResponse> notifications = (type != null)
                ? notificationQueryService.getMyNotificationsByType(type, pageable)
                : notificationQueryService.getMyNotifications(pageable);

        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách thông báo thành công", notifications));
    }

    // 5. Lấy danh sách ID người dùng mà tôi đã gửi lời mời kết bạn và đang chờ phản hồi
    @GetMapping("/friend-requests/sent-ids")
    public ResponseEntity<SuccessResponse<List<Long>>> getSentPendingFriendRequestIds() {
        List<Long> recipientIds = notificationQueryService.getSentPendingFriendRequestIds();
        return ResponseEntity.ok(
                SuccessResponse.success("Lấy danh sách lời mời kết bạn đã gửi thành công", recipientIds)
        );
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
