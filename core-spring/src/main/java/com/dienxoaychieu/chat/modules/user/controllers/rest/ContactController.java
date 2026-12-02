package com.dienxoaychieu.chat.modules.user.controllers.rest;

import com.dienxoaychieu.chat.common.dtos.SuccessResponse;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactBlockRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactFavoriteRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactFriendRequest;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryContact;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.common.interfaces.IRestore;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ICreate<ContactResponse, ContactCreateRequest> contactCreateService;
    private final IQueryContact contactQueryService;

    private final IUpdate<ContactResponse, ContactBlockRequest> contactUpdateIsBlockedService;
    private final IUpdate<ContactResponse, ContactFriendRequest> contactUpdateIsFriendService;
    private final IUpdate<ContactResponse, ContactFavoriteRequest> contactUpdateIsFavoriteService;

    private final IDelete<ContactResponse, Long> contactDeleteService;
    private final IRestore<ContactResponse, Long> contactRestoreService;

    // 1. Thêm người dùng vào danh bạ
    @PostMapping
    public ResponseEntity<SuccessResponse<ContactResponse>> createContact(
            @Valid @RequestBody ContactCreateRequest request) {
        ContactResponse response = contactCreateService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.created("Thêm liên hệ thành công", response));
    }

    // 2. Lấy toàn bộ danh bạ (có phân trang)
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getAllContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ContactResponse> contacts = contactQueryService.getAllContacts(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách danh bạ thành công", contacts));
    }

    // 3. Lấy danh sách bạn bè chính thức
    @GetMapping("/friends")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getFriends(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ContactResponse> friends = contactQueryService.getFriends(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách bạn bè thành công", friends));
    }

    // 4. Lấy danh sách bạn bè yêu thích
    @GetMapping("/friends/favorites")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getFavoriteFriends(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ContactResponse> favoriteFriends = contactQueryService.getFavoriteFriends(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách bạn bè yêu thích thành công", favoriteFriends));
    }

    // 5. Lấy danh sách người đã bị chặn
    @GetMapping("/blocked")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> getBlockedContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ContactResponse> blocked = contactQueryService.getBlockedContacts(pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách đã chặn thành công", blocked));
    }

    // 6. Tìm kiếm trong danh bạ theo nickname, username hoặc SĐT
    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<Page<ContactResponse>>> searchContacts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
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

    // 9. Cập nhật trạng thái bạn bè
    @PatchMapping("/friend")
    public ResponseEntity<SuccessResponse<ContactResponse>> updateFriendStatus(
            @Valid @RequestBody ContactFriendRequest request) {
        ContactResponse response = contactUpdateIsFriendService.update(request);
        String msg = Boolean.TRUE.equals(request.getIsFriend())
                ? "Đã xác nhận bạn bè"
                : "Đã hủy trạng thái bạn bè";
        return ResponseEntity.ok(SuccessResponse.success(msg, response));
    }

    // 10. Cập nhật trạng thái ghim yêu thích
    @PatchMapping("/favorite")
    public ResponseEntity<SuccessResponse<ContactResponse>> updateFavoriteStatus(
            @Valid @RequestBody ContactFavoriteRequest request) {
        ContactResponse response = contactUpdateIsFavoriteService.update(request);
        String msg = Boolean.TRUE.equals(request.getIsFavorite())
                ? "Đã thêm vào danh sách yêu thích"
                : "Đã bỏ khỏi danh sách yêu thích";
        return ResponseEntity.ok(SuccessResponse.success(msg, response));
    }

    // 11. Xóa mềm một liên hệ khỏi danh bạ
    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<SuccessResponse<Void>> deleteContact(
            @PathVariable Long targetUserId) {
        contactDeleteService.delete(targetUserId);
        return ResponseEntity.ok(SuccessResponse.ok("Xóa liên hệ thành công"));
    }

    // 12. Khôi phục một liên hệ đã xóa mềm
    @PatchMapping("/{targetUserId}/restore")
    public ResponseEntity<SuccessResponse<ContactResponse>> restoreContact(
            @PathVariable Long targetUserId) {
        ContactResponse response = contactRestoreService.restore(targetUserId);
        return ResponseEntity.ok(SuccessResponse.success("Khôi phục liên hệ thành công", response));
    }
}
