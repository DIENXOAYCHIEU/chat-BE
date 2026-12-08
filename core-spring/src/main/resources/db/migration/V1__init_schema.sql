-- Flyway V1: Khởi tạo toàn bộ lược đồ cơ sở dữ liệu hệ thống Chat (MySQL 8+)

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    avatar VARCHAR(500),
    bg_url VARCHAR(500),
    bio VARCHAR(500),
    role VARCHAR(20) NOT NULL,
    last_active_at DATETIME(6),
    refresh_token VARCHAR(512),
    refresh_token_expiry DATETIME(6),
    is_verified BIT(1) NOT NULL DEFAULT b'0',
    is_locked BIT(1) NOT NULL DEFAULT b'0',
    locked_until DATETIME(6),
    lock_reason VARCHAR(500),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS verification_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token VARCHAR(255) NOT NULL,
    type VARCHAR(30) NOT NULL,
    user_id BIGINT NOT NULL,
    expiry_date DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_verification_tokens_token UNIQUE (token),
    CONSTRAINT uk_user_verification_type UNIQUE (user_id, type),
    CONSTRAINT fk_verification_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS contacts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    contact_user_id BIGINT NOT NULL,
    is_friend BIT(1) NOT NULL DEFAULT b'0',
    is_favorite BIT(1) NOT NULL DEFAULT b'0',
    is_blocked BIT(1) NOT NULL DEFAULT b'0',
    last_message_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_contacts_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT fk_contacts_user FOREIGN KEY (contact_user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150),
    type VARCHAR(20) NOT NULL,
    avatar_url VARCHAR(500),
    bg_url VARCHAR(500),
    last_message_id BIGINT,
    is_locked BIT(1) NOT NULL DEFAULT b'0',
    lock_reason VARCHAR(500),
    require_approval BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS room_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL,
    last_read_message_id BIGINT,
    is_muted BIT(1) NOT NULL DEFAULT b'0',
    muted_until DATETIME(6),
    notifications_muted BIT(1) NOT NULL DEFAULT b'0',
    notifications_muted_until DATETIME(6),
    joined_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_room_user UNIQUE (room_id, user_id),
    CONSTRAINT fk_room_details_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_room_details_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS room_invites (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    code VARCHAR(32) NOT NULL,
    expires_at DATETIME(6),
    max_uses INT,
    used_count INT NOT NULL DEFAULT 0,
    is_active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT idx_invite_code UNIQUE (code),
    CONSTRAINT fk_room_invites_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_room_invites_creator FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    sender_id BIGINT,
    type VARCHAR(30) NOT NULL,
    content TEXT,
    file_url VARCHAR(500),
    file_name VARCHAR(255),
    file_size BIGINT,
    mime_type VARCHAR(120),
    reply_to_id BIGINT,
    is_edited BIT(1) NOT NULL DEFAULT b'0',
    edited_at DATETIME(6),
    is_forwarded BIT(1) NOT NULL DEFAULT b'0',
    is_deleted BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_messages_room_created_at (room_id, created_at),
    CONSTRAINT fk_messages_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users (id),
    CONSTRAINT fk_messages_reply_to FOREIGN KEY (reply_to_id) REFERENCES messages (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS message_mentioned_users (
    message_id BIGINT NOT NULL,
    user_id BIGINT,
    CONSTRAINT fk_msg_mentions_message FOREIGN KEY (message_id) REFERENCES messages (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS message_reactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    emoji VARCHAR(32) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_message_user_emoji UNIQUE (message_id, user_id, emoji),
    CONSTRAINT fk_msg_reactions_message FOREIGN KEY (message_id) REFERENCES messages (id),
    CONSTRAINT fk_msg_reactions_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pinned_messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    message_id BIGINT NOT NULL,
    pinned_by_user_id BIGINT NOT NULL,
    pinned_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_pinned_room_message UNIQUE (room_id, message_id),
    CONSTRAINT fk_pinned_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_pinned_message FOREIGN KEY (message_id) REFERENCES messages (id),
    CONSTRAINT fk_pinned_by_user FOREIGN KEY (pinned_by_user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS banned_words (
    id BIGINT NOT NULL AUTO_INCREMENT,
    keyword VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    auto_block BIT(1) NOT NULL DEFAULT b'0',
    created_by_user_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_banned_words_keyword UNIQUE (keyword),
    CONSTRAINT fk_banned_words_creator FOREIGN KEY (created_by_user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS moderation_alerts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    target_type VARCHAR(30) NOT NULL,
    target_id BIGINT NOT NULL,
    offender_user_id BIGINT NOT NULL,
    room_id BIGINT,
    category VARCHAR(50) NOT NULL,
    ai_confidence_score DOUBLE,
    ai_summary VARCHAR(1000),
    flagged_content TEXT,
    status VARCHAR(30) NOT NULL,
    action_taken VARCHAR(30) NOT NULL,
    admin_note VARCHAR(500),
    reported_by_user_id BIGINT,
    report_reason VARCHAR(500),
    reviewed_by_admin_id BIGINT,
    reviewed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    PRIMARY KEY (id),
    INDEX idx_moderation_alerts_status (status),
    CONSTRAINT fk_mod_alerts_offender FOREIGN KEY (offender_user_id) REFERENCES users (id),
    CONSTRAINT fk_mod_alerts_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT fk_mod_alerts_reporter FOREIGN KEY (reported_by_user_id) REFERENCES users (id),
    CONSTRAINT fk_mod_alerts_reviewer FOREIGN KEY (reviewed_by_admin_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sender_id BIGINT,
    target_type VARCHAR(20) NOT NULL,
    type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    title VARCHAR(150),
    content VARCHAR(500) NOT NULL,
    room_id BIGINT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_sender FOREIGN KEY (sender_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notification_recipients (
    id BIGINT NOT NULL AUTO_INCREMENT,
    notification_id BIGINT NOT NULL,
    recipient_id BIGINT NOT NULL,
    is_read BIT(1) NOT NULL DEFAULT b'0',
    read_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_notification_recipient UNIQUE (notification_id, recipient_id),
    CONSTRAINT fk_notif_recipients_notif FOREIGN KEY (notification_id) REFERENCES notifications (id),
    CONSTRAINT fk_notif_recipients_user FOREIGN KEY (recipient_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS admin_audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_id BIGINT NOT NULL,
    actor_username VARCHAR(50) NOT NULL,
    actor_role VARCHAR(20) NOT NULL,
    action VARCHAR(50) NOT NULL,
    target_type VARCHAR(50) NOT NULL,
    target_id BIGINT,
    reason VARCHAR(500),
    details VARCHAR(1000),
    ip_address VARCHAR(64),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_audit_logs_created_at (created_at),
    CONSTRAINT fk_audit_logs_actor FOREIGN KEY (actor_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
