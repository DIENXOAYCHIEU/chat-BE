package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.core.entities.PasswordResetToken;
import com.dienxoaychieu.chat.core.entities.User;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    Optional<PasswordResetToken> findByToken(String token);
    
    Optional<PasswordResetToken> findByUser(User user);

    void deleteByUser(User user);

    void deleteAllByExpiryDateBefore(LocalDateTime now);
}
