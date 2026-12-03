package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.common.enums.VerificationTypeEnum;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.entities.VerificationToken;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    // Tìm mã xác thực đang hoạt động của một user theo từng loại nghiệp vụ (đăng ký, quên mật khẩu, đặt mật khẩu)
    Optional<VerificationToken> findByUserAndType(User user, VerificationTypeEnum type);

    // Xóa toàn bộ mã xác thực của một user theo loại cụ thể
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM VerificationToken vt WHERE vt.user = :user AND vt.type = :type")
    void deleteByUserAndType(@Param("user") User user, @Param("type") VerificationTypeEnum type);

    // Dọn dẹp hàng loạt các token đã hết hạn (dùng cho Scheduled Task định kỳ)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM VerificationToken vt WHERE vt.expiryDate < :now")
    int deleteAllExpiredTokens(@Param("now") LocalDateTime now);
}
