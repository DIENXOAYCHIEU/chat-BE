package com.dienxoaychieu.chat.modules.user.services.contact;

import com.dienxoaychieu.chat.core.broker.presence.PresenceSnapshot;
import com.dienxoaychieu.chat.core.broker.presence.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import com.dienxoaychieu.chat.modules.user.mappers.ContactMapper;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Truy vấn danh sách danh bạ, chặn, yêu thích và tìm kiếm liên hệ
@Service("contactQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactQueryService {

    private final ContactRepository contactRepository;
    private final BaseUserService baseUserService;
    private final ContactMapper contactMapper;
    private final RedisPresenceService redisPresenceService;

    // Danh sách các trường hợp lệ cho phép client truyền vào tham số ?sort=
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "contactUser.name",
            "lastMessageAt",
            "createdAt",
            "updatedAt"
    );

    // Lấy toàn bộ danh bạ của người dùng hiện tại (mặc định A-Z)
    public Page<ContactResponse> getAllContacts(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Contact> contacts = contactRepository.findAllByOwner(currentUser.getId(), sanitizePageable(pageable));
        return enrichPresence(contactMapper.toContactResponsePage(contacts));
    }

    // Lấy danh sách bạn bè yêu thích (mặc định A-Z)
    public Page<ContactResponse> getFavoriteFriends(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Contact> favoriteFriends = contactRepository.findFavoriteFriends(currentUser.getId(), sanitizePageable(pageable));
        return enrichPresence(contactMapper.toContactResponsePage(favoriteFriends));
    }

    // Lấy danh sách bạn bè chính thức (mặc định A-Z)
    public Page<ContactResponse> getFriends(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Contact> friends = contactRepository.findFriends(currentUser.getId(), sanitizePageable(pageable));
        return enrichPresence(contactMapper.toContactResponsePage(friends));
    }

    // Lấy danh sách người dùng đã bị chặn (mặc định A-Z)
    public Page<ContactResponse> getBlockedContacts(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Contact> blocked = contactRepository.findBlocked(currentUser.getId(), sanitizePageable(pageable));
        return enrichPresence(contactMapper.toContactResponsePage(blocked));
    }

    // Tìm kiếm trong danh bạ theo từ khóa (mặc định A-Z)
    public Page<ContactResponse> searchContacts(String keyword, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

        if (keyword == null || keyword.isBlank()) {
            return getAllContacts(pageable);
        }

        Page<Contact> results = contactRepository.search(currentUser.getId(), keyword.trim(), sanitizePageable(pageable));
        return enrichPresence(contactMapper.toContactResponsePage(results));
    }

    // Lấy thông tin chi tiết một liên hệ theo ID người dùng mục tiêu
    public ContactResponse getContactDetail(Long targetUserId) {
        User currentUser = baseUserService.getCurrentUser();
        Contact contact = findActiveContact(currentUser.getId(), targetUserId);
        ContactResponse response = contactMapper.toContactResponse(contact);
        enrichPresence(List.of(response));
        return response;
    }

    private Page<ContactResponse> enrichPresence(Page<ContactResponse> page) {
        enrichPresence(page.getContent());
        return page;
    }

    private void enrichPresence(List<ContactResponse> contacts) {
        if (contacts == null || contacts.isEmpty()) {
            return;
        }
        List<String> usernames = contacts.stream()
                .map(ContactResponse::getUsername)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<String, PresenceSnapshot> presenceMap = redisPresenceService.getPresenceMap(usernames);
        for (ContactResponse contact : contacts) {
            PresenceSnapshot snapshot = presenceMap.get(contact.getUsername());
            if (snapshot != null) {
                contact.setOnline(snapshot.online());
                if (snapshot.lastSeen() != null) {
                    contact.setLastActiveAt(snapshot.lastSeen());
                }
            }
        }
    }

    // Tìm thực thể Contact đang hoạt động giữa hai người dùng
    public Contact findActiveContact(Long ownerId, Long targetUserId) {
        return contactRepository.findContact(ownerId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người liên hệ trong danh bạ"));
    }

    // Chuẩn hóa Pageable: lọc các trường sort hợp lệ, nếu không có thì mặc định sắp xếp tên A-Z (ASC)
    private Pageable sanitizePageable(Pageable pageable) {
        Sort defaultSort = Sort.by(Sort.Direction.ASC, "contactUser.name");
        if (pageable == null || pageable.isUnpaged()) {
            return Pageable.unpaged(defaultSort);
        }

        if (pageable.getSort().isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), defaultSort);
        }

        List<Sort.Order> validOrders = pageable.getSort().stream()
                .filter(order -> ALLOWED_SORT_FIELDS.contains(order.getProperty()))
                .toList();

        Sort finalSort = validOrders.isEmpty() ? defaultSort : Sort.by(validOrders);
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), finalSort);
    }
}
