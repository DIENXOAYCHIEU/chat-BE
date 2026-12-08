package com.dienxoaychieu.chat.modules.user.api.user;

import com.dienxoaychieu.chat.modules.user.api.dto.request.ChangePasswordRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.request.UpdateProfileRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.modules.user.api.dto.request.UserSearchRequest;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import com.dienxoaychieu.chat.common.usecase.SearchUseCase;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

// Tiếp nhận API tìm kiếm người dùng, cập nhật hồ sơ, mật khẩu và ảnh cá nhân
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    @Qualifier("userChangePasswordService")
    private final UpdateUseCase<UserDto, ChangePasswordRequest> userChangePasswordService;

    @Qualifier("userUpdateProfileService")
    private final UpdateUseCase<UserDto, UpdateProfileRequest> userUpdateProfileService;

    @Qualifier("userUpdateAvtService")
    private final UpdateUseCase<UserDto, MultipartFile> userUpdateAvtService;

    @Qualifier("userUpdateBgService")
    private final UpdateUseCase<UserDto, MultipartFile> userUpdateBgService;

    @Qualifier("userSearchService")
    private final SearchUseCase<Page<UserDto>, UserSearchRequest> userSearchService;

    // Tìm kiếm người dùng theo từ khóa (tên, username, email) có phân trang
    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<Page<UserDto>>> searchUsers(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<UserDto> result = userSearchService.search(new UserSearchRequest(keyword, pageable));
        return ResponseEntity.ok(SuccessResponse.success("Tìm kiếm người dùng thành công", result));
    }

    // Cập nhật thông tin hồ sơ cá nhân (tên hiển thị, tiểu sử)
    @PutMapping("/profile")
    public ResponseEntity<SuccessResponse<UserDto>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        UserDto result = userUpdateProfileService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật thông tin cá nhân thành công", result));
    }

    // Đổi mật khẩu khi người dùng đã đăng nhập (yêu cầu nhập mật khẩu cũ)
    @PatchMapping("/password")
    public ResponseEntity<SuccessResponse<UserDto>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        UserDto result = userChangePasswordService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Đổi mật khẩu thành công", result));
    }

    // Tải lên và cập nhật ảnh đại diện (avatar) mới
    @PatchMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<UserDto>> updateAvatar(
            @RequestParam("avatar") MultipartFile file
    ) {
        UserDto result = userUpdateAvtService.update(file);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật ảnh đại diện thành công", result));
    }

    // Tải lên và cập nhật ảnh bìa (background) mới
    @PatchMapping(value = "/background", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<UserDto>> updateBackground(
            @RequestParam("background") MultipartFile file
    ) {
        UserDto result = userUpdateBgService.update(file);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật ảnh bìa thành công", result));
    }
}
