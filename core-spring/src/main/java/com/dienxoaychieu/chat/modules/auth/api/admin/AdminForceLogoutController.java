package com.dienxoaychieu.chat.modules.auth.api.admin;

import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Cưỡng chế đăng xuất người dùng khỏi mọi phiên làm việc (thuộc module auth)
@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasAuthority('ADMIN_PANEL_ACCESS')")
@RequiredArgsConstructor
public class AdminForceLogoutController {

    private final UpdateUseCase<Void, Long> adminForceLogoutService;

    @PostMapping("/{userId}/force-logout")
    public ResponseEntity<SuccessResponse<Void>> forceLogoutUser(@PathVariable Long userId) {
        adminForceLogoutService.update(userId);
        return ResponseEntity.ok(SuccessResponse.ok("Đã đăng xuất người dùng khỏi tất cả thiết bị"));
    }
}
