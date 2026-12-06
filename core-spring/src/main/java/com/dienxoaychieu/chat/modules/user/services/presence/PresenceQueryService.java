package com.dienxoaychieu.chat.modules.user.services.presence;

import com.dienxoaychieu.chat.core.broker.presence.PresenceSnapshot;
import com.dienxoaychieu.chat.core.broker.presence.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.modules.user.dtos.presence.UserPresenceResponse;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lấy trạng thái trực tuyến từ Redis cho một hoặc nhiều người dùng
@Service("presenceQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PresenceQueryService {

    private final BaseUserService baseUserService;
    private final BaseRoomService baseRoomService;
    private final UserRepository userRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final ContactRepository contactRepository;
    private final RedisPresenceService redisPresenceService;

    // Lấy trạng thái online / lastSeen của một người dùng
    public UserPresenceResponse getUserPresence(Long userId) {
        User user = baseUserService.findById(userId);
        return mapWithPresence(List.of(user)).get(0);
    }

    // Lấy trạng thái online / lastSeen của nhiều người dùng theo danh sách ID
    public List<UserPresenceResponse> getUsersPresence(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<User> users = userRepository.findAllById(userIds);
        return mapWithPresence(users);
    }

    // Lấy trạng thái online / lastSeen của toàn bộ thành viên trong phòng chat
    public List<UserPresenceResponse> getRoomMembersPresence(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

        List<User> members = roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                .map(RoomDetail::getUser)
                .filter(Objects::nonNull)
                .toList();
        return mapWithPresence(members);
    }

    // Lấy trạng thái online / lastSeen của danh sách bạn bè hiện tại
    public List<UserPresenceResponse> getFriendsPresence() {
        User currentUser = baseUserService.getCurrentUser();
        List<User> friends = contactRepository.findFriends(currentUser.getId(), Pageable.unpaged())
                .getContent()
                .stream()
                .map(Contact::getContactUser)
                .filter(Objects::nonNull)
                .toList();
        return mapWithPresence(friends);
    }

    private List<UserPresenceResponse> mapWithPresence(List<User> users) {
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> usernames = users.stream()
                .map(User::getUsername)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<String, PresenceSnapshot> presenceMap = redisPresenceService.getPresenceMap(usernames);
        return users.stream()
                .map(user -> toResponse(user, presenceMap.get(user.getUsername())))
                .toList();
    }

    private UserPresenceResponse toResponse(User user, PresenceSnapshot snapshot) {
        boolean online = snapshot != null && snapshot.online();
        LocalDateTime lastSeen = (snapshot != null && snapshot.lastSeen() != null)
                ? snapshot.lastSeen()
                : user.getLastActiveAt();

        return UserPresenceResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .avatar(user.getAvatar())
                .isOnline(online)
                .lastSeen(lastSeen)
                .build();
    }
}
