-- Flyway V2: Bổ sung cột và UNIQUE constraint chống trùng lặp (Idempotency) cho Redis Stream at-least-once

ALTER TABLE messages
    ADD COLUMN client_message_id VARCHAR(64) NULL AFTER id,
    ADD CONSTRAINT uk_messages_client_message_id UNIQUE (client_message_id);

ALTER TABLE moderation_alerts
    ADD COLUMN ai_idempotency_key VARCHAR(128) NULL AFTER ai_summary,
    ADD CONSTRAINT uk_moderation_alerts_ai_idempotency_key UNIQUE (ai_idempotency_key);
