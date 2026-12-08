package com.dienxoaychieu.chat.modules.user.api.user;

import com.dienxoaychieu.chat.modules.user.api.dto.request.ContactBlockRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.request.ContactCreateRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.request.ContactFavoriteRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.ContactResponse;
import com.dienxoaychieu.chat.modules.user.application.service.ContactQueryService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import com.dienxoaychieu.chat.common.usecase.RestoreUseCase;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API quản lý danh bạ, chặn/bỏ chặn và đánh dấu yêu thích
@RestController
@RequestMapping("/api/v1/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final CreateUseCase<ContactResponse, ContactCreateRequest> contactCreateService;
    private final ContactQueryService contactQueryService;

    private final UpdateUseCase<ContactResponse, ContactBlockRequest> contactUpdateIsBlockedService;
    private final UpdateUseCase<ContactResponse, ContactFavoriteRequest> contactUpdateIsFavoriteService;

    private final DeleteUseCase<ContactResponse, Long> contactDeleteService;
    private final RestoreUseCase<ContactResponse, Long> contactRestoreService;

    // 1. Thêm người dùng vào danh bạ theo email
    @PostMapping
    public ResponseEntity<SuccessResponse<ContactResponse>> createContact(
            @Valid @RequestBody ContactCreateRequest request) {
        ContactResponse response = contactCreateService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Thêm liên hệ thành công", response));
    }

    // 2. Lấy toàn bộ danh bạ (có phân trang & sắp xếp động, mặc định A-Z)
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getAllContacts(
            @PageableDefault(size = 20, sort = "contactUser.name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ContactResponse> contacts = contactQueryService.getAllContacts(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách danh bạ thành công", contacts));
    }

    // 3. Lấy danh sách bạn bè chính thức (mặc định A-Z)
    @GetMapping("/friends")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getFriends(
            @PageableDefault(size = 20, sort = "contactUser.name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ContactResponse> friends = contactQueryService.getFriends(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách bạn bè thành công", friends));
    }

    // 4. Lấy danh sách bạn bè yêu thích (mặc định A-Z)
    @GetMapping("/friends/favorites")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getFavoriteFriends(
            @PageableDefault(size = 20, sort = "contactUser.name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ContactResponse> favoriteFriends = contactQueryService.getFavoriteFriends(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách bạn bè yêu thích thành công", favoriteFriends));
    }

    // 5. Lấy danh sách người đã bị chặn (mặc định A-Z)
    @GetMapping("/blocked")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getBlockedContacts(
            @PageableDefault(size = 20, sort = "contactUser.name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ContactResponse> blocked = contactQueryService.getBlockedContacts(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách đã chặn thành công", blocked));
    }

    // 6. Tìm kiếm trong danh bạ theo tên, username hoặc email (mặc định A-Z)
    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> searchContacts(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "contactUser.name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ContactResponse> results = contactQueryService.searchContacts(keyword, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Tìm kiếm danh bạ thành công", results));
    }

    // 7. Xem chi tiết một liên hệ theo targetUserId
    @GetMapping("/{targetUserId}")
    public ResponseEntity<SuccessResponse<ContactResponse>> getContactDetail(
            @PathVariable Long targetUserId) {
        ContactResponse contact = contactQueryService.getContactDetail(targetUserId);
        return ResponseEntity.ok(SuccessResponse.success(contact));
    }

    // 8. Cập nhật trạng thái chặn / bỏ chặn
    @PatchMapping("/block")
    public ResponseEntity<SuccessResponse<ContactResponse>> updateBlockedStatus(
            @Valid @RequestBody ContactBlockRequest request) {
        ContactResponse response = contactUpdateIsBlockedService.update(request);
        String msg = Boolean.TRUE.equals(request.getIsBlocked())
                ? "Đã chặn người dùng"
                : "Đã bỏ chặn người dùng";
        return ResponseEntity.ok(SuccessResponse.success(msg, response));
    }

    // 9. Cập nhật trạng thái ghim yêu thích
    @PatchMapping("/favorite")
    public ResponseEntity<SuccessResponse<ContactResponse>> updateFavoriteStatus(
            @Valid @RequestBody ContactFavoriteRequest request) {
        ContactResponse response = contactUpdateIsFavoriteService.update(request);
        String msg = Boolean.TRUE.equals(request.getIsFavorite())
                ? "Đã thêm vào danh sách yêu thích"
                : "Đã bỏ khỏi danh sách yêu thích";
        return ResponseEntity.ok(SuccessResponse.success(msg, response));
    }

    // 10. Xóa mềm một liên hệ khỏi danh bạ
    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<SuccessResponse<Void>> deleteContact(
            @PathVariable Long targetUserId) {
        contactDeleteService.delete(targetUserId);
        return ResponseEntity.ok(SuccessResponse.ok("Xóa liên hệ thành công"));
    }

    // 11. Khôi phục một liên hệ đã xóa mềm
    @PatchMapping("/{targetUserId}/restore")
    public ResponseEntity<SuccessResponse<ContactResponse>> restoreContact(
            @PathVariable Long targetUserId) {
        ContactResponse response = contactRestoreService.restore(targetUserId);
        return ResponseEntity.ok(SuccessResponse.success("Khôi phục liên hệ thành công", response));
    }
}
