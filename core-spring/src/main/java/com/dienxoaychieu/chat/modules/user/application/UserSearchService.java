package com.dienxoaychieu.chat.modules.user.application;

import com.dienxoaychieu.chat.modules.user.api.UserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.UserDto;
import com.dienxoaychieu.chat.modules.user.api.dto.UserSearchRequest;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.modules.user.domain.UserRepository;
import com.dienxoaychieu.chat.shared.web.interfaces.ISearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tìm kiếm người dùng theo từ khóa có phân trang
@Service("userSearchService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSearchService implements ISearch<Page<UserDto>, UserSearchRequest> {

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
