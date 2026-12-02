package com.dienxoaychieu.chat.core.entities;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE users SET deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "username", nullable = false, unique = true, length = 50)
  private String username;

  @Column(name = "email", nullable = false, unique = true, length = 100)
  private String email;

  @Column(name = "phone", nullable = false, unique = true, length = 15)
  private String phone;

  @Column(name = "password", nullable = false, length = 255)
  private String password;

  @Column(name = "avatar", length = 255)
  private String avatar;

  @Column(name = "bg_url", length = 255)
  private String bgUrl;

  @Column(name = "name", nullable = false, length = 100)
  private String name;

  @Column(name = "bio", length = 500)
  private String bio;

  @Builder.Default
  @Column(name = "last_active_at")
  private LocalDateTime lastActiveAt = LocalDateTime.now();

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false, length = 20)
  private RoleEnum role = RoleEnum.USER;

  @Column(name = "refresh_token", length = 512)
  private String refreshToken;

  @Column(name = "refresh_token_expiry")
  private LocalDateTime refreshTokenExpiry;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @Column(name = "deleted_at")
  private LocalDateTime deletedAt;

  @Builder.Default
  @Column(name = "is_locked", nullable = false)
  private boolean isLocked = false;

  @Column(name = "locked_until")
  private LocalDateTime lockedUntil;

  @Column(name = "lock_reason", length = 500)
  private String lockReason;
}
