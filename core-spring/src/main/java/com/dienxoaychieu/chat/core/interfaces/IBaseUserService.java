package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.core.entities.User;
import java.util.Collection;
import java.util.List;

public interface IBaseUserService {

    // Kiểm tra tên đăng nhập đã tồn tại chưa (ném lỗi DuplicateResourceException nếu trùng)
    void existsByUsername(String username);

    // Kiểm tra email đã tồn tại chưa (ném lỗi DuplicateResourceException nếu trùng)
    void existsByEmail(String email);

    // Tìm người dùng đang hoạt động theo ID (ném lỗi nếu không tìm thấy hoặc đã xóa mềm)
    User findById(Long userId);

    // Tìm người dùng theo ID bao gồm cả bản ghi đã xóa mềm (dùng cho Admin/khôi phục tài khoản)
    User findRawById(Long userId);

    // Tìm người dùng theo địa chỉ email
    User findByEmail(String email);

    // Tìm người dùng theo tên đăng nhập (username)
    User findByUsername(String username);

    // Tìm người dùng theo tên hiển thị (name)
    User findByName(String name);

    // Lấy thực thể User của người dùng đang đăng nhập từ SecurityContext
    User getCurrentUser();

    // Lấy danh sách thực thể User theo tập hợp ID (ném lỗi nếu thiếu bất kỳ user nào)
    List<User> findAllByIds(Collection<Long> ids);

    // Kiểm tra trạng thái khóa tài khoản và tự động mở khóa nếu đã hết thời hạn phạt
    void validateAndAutoUnlockIfExpired(User user);

    // Thu hồi (xóa) refresh token hiện tại của người dùng khi đăng xuất hoặc đổi mật khẩu
    void revokeRefreshToken(User user);
}
