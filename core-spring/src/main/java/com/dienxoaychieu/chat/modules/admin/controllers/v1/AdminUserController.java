package com.dienxoaychieu.chat.modules.admin.controllers.v1;

import com.dienxoaychieu.chat.core.dtos.SuccessResponse;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.interfaces.IRestore;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.admin.dtos.user.*;
import com.dienxoaychieu.chat.modules.admin.services.user.AdminUserQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API quản lý tài khoản người dùng (khóa, phân quyền, xóa, khôi phục) cho Admin
@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserQueryService adminUserQueryService;
    private final IUpdate<AdminUserResponse, AdminUpdateUserStatusRequest> adminUpdateUserStatusService;
    private final IUpdate<AdminUserResponse, AdminUpdateUserRoleRequest> adminUpdateUserRoleService;
    private final IUpdate<Void, Long> adminForceLogoutService;
    private final IDelete<Void, Long> adminDeleteUserService;
    private final IRestore<AdminUserResponse, Long> adminRestoreUserService;

    // 1. Lấy danh sách & lọc người dùng (theo keyword, role, trạng thái xác thực, khóa, xóa)
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<AdminUserResponse>>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(required = false) Boolean isVerified,
            @RequestParam(required = false) Boolean isLocked,
            @RequestParam(required = false) Boolean isDeleted,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        AdminUserFilterRequest filter = new AdminUserFilterRequest(keyword, role, isVerified, isLocked, isDeleted);
        Page<AdminUserResponse> users = adminUserQueryService.getUsers(filter, pageable);
        return ResponseEntity.ok(SuccessResponse.success("Lấy danh sách người dùng thành công", users));
    }

    // 2. Xem chi tiết hồ sơ + lịch sử hoạt động của 1 user
    @GetMapping("/{userId}")
    public ResponseEntity<SuccessResponse<AdminUserDetailResponse>> getUserDetail(@PathVariable Long userId) {
        AdminUserDetailResponse detail = adminUserQueryService.getUserDetail(userId);
        return ResponseEntity.ok(SuccessResponse.success("Lấy chi tiết người dùng thành công", detail));
    }

    // 3. Khóa / Mở khóa tài khoản (kèm lý do khóa & thời hạn khóa)
    @PatchMapping("/{userId}/status")
    public ResponseEntity<SuccessResponse<AdminUserResponse>> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUpdateUserStatusRequest request
    ) {
        request.setUserId(userId);
        AdminUserResponse response = adminUpdateUserStatusService.update(request);
        String msg = Boolean.TRUE.equals(request.getIsLocked())
                ? "Đã khóa tài khoản người dùng"
                : "Đã mở khóa tài khoản người dùng";
        return ResponseEntity.ok(SuccessResponse.success(msg, response));
    }

    // 4. Thay đổi vai trò (chỉ DEV hoặc ADMIN cấp cao mới được chỉnh role)
    @PatchMapping("/{userId}/role")
    @PreAuthorize("hasRole('DEV')")
    public ResponseEntity<SuccessResponse<AdminUserResponse>> updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUpdateUserRoleRequest request
    ) {
        request.setUserId(userId);
        AdminUserResponse response = adminUpdateUserRoleService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật vai trò người dùng thành công", response));
    }

    // 5. Cưỡng chế đăng xuất (thu hồi toàn bộ phiên đăng nhập / refresh token của user)
    @PostMapping("/{userId}/force-logout")
    public ResponseEntity<SuccessResponse<Void>> forceLogoutUser(@PathVariable Long userId) {
        adminForceLogoutService.update(userId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã đăng xuất người dùng khỏi tất cả thiết bị"));
    }

    // 6. Xóa mềm tài khoản
    @DeleteMapping("/{userId}")
    public ResponseEntity<SuccessResponse<Void>> deleteUser(@PathVariable Long userId) {
        adminDeleteUserService.delete(userId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã xóa tài khoản người dùng"));
    }

    // 7. Khôi phục tài khoản đã xóa mềm
    @PatchMapping("/{userId}/restore")
    public ResponseEntity<SuccessResponse<AdminUserResponse>> restoreUser(@PathVariable Long userId) {
        AdminUserResponse response = adminRestoreUserService.restore(userId);
        return ResponseEntity.ok(SuccessResponse.success("Khôi phục tài khoản thành công", response));
    }
}
