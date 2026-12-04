package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.core.interfaces.ISearch;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserSearchRequest;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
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
    private final BaseUserService baseUserService;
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
