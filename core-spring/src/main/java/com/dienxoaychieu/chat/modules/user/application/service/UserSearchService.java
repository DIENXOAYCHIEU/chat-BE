package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.api.mapper.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import com.dienxoaychieu.chat.modules.user.api.dto.request.UserSearchRequest;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.usecase.SearchUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tìm kiếm người dùng theo từ khóa có phân trang
@Service("userSearchService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSearchService implements SearchUseCase<Page<UserDto>, UserSearchRequest> {

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final UserMapper userMapper;

    // Tìm kiếm người dùng theo từ khóa (loại trừ chính mình) và phân trang kết quả
    @Override
    public Page<UserDto> search(UserSearchRequest request) {
        String keyword = (request.keyword() != null) ? request.keyword().trim() : "";
        User currentUser = baseUserService.getCurrentUser();

        Page<User> userPage = userRepository.searchUsersExcludeSelf(
            keyword,
            currentUser.getId(),
            request.pageable()
        );

        return userPage.map(userMapper::toUserDto);
    }
}
