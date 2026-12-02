package com.dienxoaychieu.chat.modules.user.services.user;

import com.dienxoaychieu.chat.modules.user.dtos.user.UserDto;
import com.dienxoaychieu.chat.modules.user.dtos.user.UserSearchRequest;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.ISearch;
import com.dienxoaychieu.chat.modules.user.mappers.UserMapper;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userSearchService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSearchService implements ISearch<Page<UserDto>, UserSearchRequest> {

    private final UserRepository userRepository;
    private final IBaseUserService userQueryService;
    private final UserMapper userMapper;

    @Override
    public Page<UserDto> search(UserSearchRequest request) {
        String keyword = (request.keyword() != null) ? request.keyword().trim() : "";
        User currentUser = userQueryService.getCurrentUser();

        Page<User> userPage = userRepository.searchUsersExcludeSelf(
            keyword,
            currentUser.getId(),
            request.pageable()
        );

        return userPage.map(userMapper::toUserDto);
    }
}
