-- ===============================
-- Timestamp Alteration Migration
-- ===============================
-- This migration alters the default timestamp to use UTC_TIMESTAMP(6)

ALTER TABLE users
    MODIFY COLUMN created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
    MODIFY COLUMN updated_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE user_tokens
    MODIFY COLUMN issued_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE rooms
    MODIFY COLUMN created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE room_members
    MODIFY COLUMN joined_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE my_temp_canned_message
    MODIFY COLUMN created_at DATETIME DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE recent_canned_message
    MODIFY COLUMN used_at DATETIME DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE messages
    MODIFY COLUMN created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE message_translations
    MODIFY COLUMN created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE review_texts
    MODIFY COLUMN registered_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
    MODIFY COLUMN updated_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));

ALTER TABLE room_read_offsets
    MODIFY COLUMN last_read_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6));
