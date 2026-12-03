package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.core.entities.Contact;
import com.dienxoaychieu.chat.modules.user.dtos.contact.ContactResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryContact {

    // Lấy toàn bộ danh bạ đang hoạt động của người dùng hiện tại
    Page<ContactResponse> getAllContacts(Pageable pageable);

    // Lấy danh sách bạn bè yêu thích (không bị chặn)
    Page<ContactResponse> getFavoriteFriends(Pageable pageable);

    // Lấy danh sách bạn bè chính thức (không bị chặn)
    Page<ContactResponse> getFriends(Pageable pageable);

    // Lấy danh sách người dùng đã bị chặn
    Page<ContactResponse> getBlockedContacts(Pageable pageable);

    // Tìm kiếm trong danh bạ theo tên, username hoặc email
    Page<ContactResponse> searchContacts(String keyword, Pageable pageable);

    // Lấy thông tin chi tiết một liên hệ theo ID người dùng mục tiêu
    ContactResponse getContactDetail(Long targetUserId);

    // Tìm thực thể Contact đang hoạt động giữa hai người dùng (dùng nội bộ giữa các service)
    Contact findActiveContact(Long ownerId, Long targetUserId);
}
