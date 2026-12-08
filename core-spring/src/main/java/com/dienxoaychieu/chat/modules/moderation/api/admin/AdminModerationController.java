package com.dienxoaychieu.chat.modules.moderation.api.admin;

import com.dienxoaychieu.chat.modules.moderation.api.dto.request.BannedWordCreateRequest;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.BannedWordResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertDetailResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.moderation.application.service.ModerationQueryService;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.modules.room.api.dto.request.AdminRoomLockRequest;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API quản lý cảnh báo vi phạm, khóa phòng, xóa tin và từ khóa cấm
@RestController
@RequestMapping("/api/v1/admin/moderation")
@PreAuthorize("hasAuthority('ADMIN_PANEL_ACCESS')")
@RequiredArgsConstructor
public class AdminModerationController {

    private final ModerationQueryService moderationQueryService;
    private final UpdateUseCase<ModerationAlertResponse, ModerationResolveRequest> moderationResolveService;
    private final DeleteUseCase<Void, Long> adminDeleteMessageService;
    private final UpdateUseCase<Void, AdminRoomLockRequest> adminRoomLockService;

    private final CreateUseCase<BannedWordResponse, BannedWordCreateRequest> bannedWordCreateService;
    private final DeleteUseCase<Void, Long> bannedWordDeleteService;

    // 1. Lấy danh sách cảnh báo vi phạm từ AI
    @GetMapping("/alerts")
    public ResponseEntity<SuccessResponse<Page<ModerationAlertResponse>>> getModerationAlerts(
            @RequestParam(required = false) ModerationStatusEnum status,
            @RequestParam(required = false) ModerationTargetTypeEnum targetType,
            @RequestParam(required = false) ViolationCategoryEnum category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ModerationAlertResponse> alerts =
                moderationQueryService.getAlerts(status, targetType, category, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách cảnh báo kiểm duyệt thành công", alerts));
    }

    // 2. Xem chi tiết cảnh báo + ngữ cảnh tin nhắn xung quanh
    @GetMapping("/alerts/{alertId}")
    public ResponseEntity<SuccessResponse<ModerationAlertDetailResponse>> getAlertDetail(
            @PathVariable Long alertId
    ) {
        ModerationAlertDetailResponse detail = moderationQueryService.getAlertDetail(alertId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy chi tiết cảnh báo thành công", detail));
    }

    // 3. Admin/Dev xử lý cảnh báo AI (Xác nhận & phạt, hoặc Bỏ qua)
    @PatchMapping("/alerts/{alertId}/resolve")
    public ResponseEntity<SuccessResponse<ModerationAlertResponse>> resolveAlert(
            @PathVariable Long alertId,
            @Valid @RequestBody ModerationResolveRequest request
    ) {
        request.setAlertId(alertId);
        ModerationAlertResponse response = moderationResolveService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Đã xử lý cảnh báo kiểm duyệt", response));
    }

    // 4. Gỡ bỏ tin nhắn vi phạm tiêu chuẩn cộng đồng
    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<SuccessResponse<Void>> removeViolatingMessage(@PathVariable Long messageId) {
        adminDeleteMessageService.delete(messageId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã gỡ tin nhắn vi phạm"));
    }

    // 5. Khóa / Mở khóa phòng chat nhóm vi phạm
    @PatchMapping("/rooms/{roomId}/lock")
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

    // 6. Quản lý danh sách từ khóa cấm (Banned Words)
    @GetMapping("/banned-words")
    public ResponseEntity<SuccessResponse<Page<BannedWordResponse>>> getBannedWords(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BannedWordResponse> words = moderationQueryService.getBannedWords(keyword, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách từ khóa cấm thành công", words));
    }

    @PostMapping("/banned-words")
    public ResponseEntity<SuccessResponse<BannedWordResponse>> addBannedWord(
            @Valid @RequestBody BannedWordCreateRequest request
    ) {
        BannedWordResponse response = bannedWordCreateService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Đã thêm từ khóa cấm", response));
    }

    @DeleteMapping("/banned-words/{wordId}")
    public ResponseEntity<SuccessResponse<Void>> deleteBannedWord(@PathVariable Long wordId) {
        bannedWordDeleteService.delete(wordId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã xóa từ khóa cấm"));
    }
}
