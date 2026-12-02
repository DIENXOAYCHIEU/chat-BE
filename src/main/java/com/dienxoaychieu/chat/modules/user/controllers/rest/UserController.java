package com.dienxoaychieu.chat.modules.user.controllers.rest;

import com.dienxoaychieu.chat.common.dtos.SuccessResponse;
import com.dienxoaychieu.chat.modules.user.dtos.user.ChangePasswordRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UpdateProfileRequest;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserSearchRequest;
import com.dienxoaychieu.chat.common.interfaces.ISearch;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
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

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    @Qualifier("userChangePasswordService")
    private final IUpdate<UserDto, ChangePasswordRequest> userChangePasswordService;

    @Qualifier("userUpdateProfileService")
    private final IUpdate<UserDto, UpdateProfileRequest> userUpdateProfileService;

    @Qualifier("userUpdateAvtService")
    private final IUpdate<UserDto, MultipartFile> userUpdateAvtService;

    @Qualifier("userUpdateBgService")
    private final IUpdate<UserDto, MultipartFile> userUpdateBgService;

    @Qualifier("userSearchService")
    private final ISearch<Page<UserDto>, UserSearchRequest> userSearchService;

    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<Page<UserDto>>> searchUsers(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<UserDto> result = userSearchService.search(new UserSearchRequest(keyword, pageable));
        return ResponseEntity.ok(SuccessResponse.success("Tìm kiếm người dùng thành công", result));
    }

    @PutMapping("/profile")
    public ResponseEntity<SuccessResponse<UserDto>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        UserDto result = userUpdateProfileService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật thông tin cá nhân thành công", result));
    }

    @PatchMapping("/password")
    public ResponseEntity<SuccessResponse<UserDto>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        UserDto result = userChangePasswordService.update(request);
        return ResponseEntity.ok(SuccessResponse.success("Đổi mật khẩu thành công", result));
    }

    @PatchMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<UserDto>> updateAvatar(
            @RequestParam("avatar") MultipartFile file
    ) {
        UserDto result = userUpdateAvtService.update(file);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật ảnh đại diện thành công", result));
    }

    @PatchMapping(value = "/background", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<UserDto>> updateBackground(
            @RequestParam("background") MultipartFile file
    ) {
        UserDto result = userUpdateBgService.update(file);
        return ResponseEntity.ok(SuccessResponse.success("Cập nhật ảnh bìa thành công", result));
    }
}
