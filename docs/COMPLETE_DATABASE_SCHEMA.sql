-- ===============================
-- COMPLETE DATABASE SCHEMA
-- ===============================
-- This file contains the complete database schema compiled from all migration scripts
-- Generated on: November 26, 2025
-- Database: shien_dev
-- Purpose: Review and documentation of the complete database structure
--
-- Migration History:
-- V1  - Initial schema (users, rooms, canned messages)
-- V2  - Add romanized_name to users
-- V3  - Add messages table
-- V4  - Add message_translations table
-- V5  - Add review_texts table
-- V6  - Add room_read_offsets table
-- V7  - Populate room_read_offsets
-- V8  - Add message_images table
-- V9  - Add room_events table
-- V10 - Add image_key and presigned_url_expires_at to users
-- V11 - Alter timestamp columns to use UTC_TIMESTAMP(6)
-- V12 - Add image_key, presigned_url, and presigned_url_expires_at to rooms
-- V13 - Add deleted_text column to messages with constraint
-- V14 - Update deleted_text language format
-- ===============================

-- ===============================
-- USERS AND AUTHENTICATION
-- ===============================

-- Users table
CREATE TABLE IF NOT EXISTS users (
  user_id BIGINT NOT NULL AUTO_INCREMENT,
  first_name VARCHAR(50) NOT NULL,
  last_name VARCHAR(50) NOT NULL,
  romanized_name VARCHAR(100) NOT NULL DEFAULT '',
  email VARCHAR(100) UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  avatar_url TEXT,
  image_key VARCHAR(512),
  presigned_url_expires_at DATETIME,
  native_language ENUM('ja', 'vi', 'id', 'tl') NOT NULL DEFAULT 'ja',
  status ENUM('active', 'inactive') NOT NULL DEFAULT 'active',
  created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
  updated_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (user_id)
);

-- User tokens for authentication
CREATE TABLE IF NOT EXISTS user_tokens (
  token_id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  refresh_token VARCHAR(512) NOT NULL,
  issued_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
  expires_at DATETIME(6) NOT NULL,
  is_revoked BOOLEAN DEFAULT FALSE,
  PRIMARY KEY (token_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ===============================
-- ROOMS AND MEMBERS
-- ===============================

-- Rooms table
CREATE TABLE IF NOT EXISTS rooms (
  room_id BIGINT NOT NULL AUTO_INCREMENT,
  room_name VARCHAR(100) NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
  last_message_id BIGINT,
  last_message_at DATETIME(6) NULL,
  last_room_seq BIGINT NOT NULL DEFAULT 0,
  message_count BIGINT NOT NULL DEFAULT 0,
  member_count INT NOT NULL DEFAULT 0,
  metadata VARCHAR(100) NULL,
  image_key VARCHAR(255) NULL,
  presigned_url TEXT NULL,
  presigned_url_expires_at DATETIME(6) NULL,
  PRIMARY KEY (room_id)
);

-- Room members (junction table)
CREATE TABLE IF NOT EXISTS room_members (
  user_id BIGINT NOT NULL,
  room_id BIGINT NOT NULL,
  joined_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
  PRIMARY KEY (user_id, room_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
  INDEX idx_room_id (room_id),
  INDEX idx_user_id (user_id)
);

-- Room read offsets (track last read message per user per room)
CREATE TABLE IF NOT EXISTS room_read_offsets (
    user_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    last_read_message_room_seq BIGINT NOT NULL,
    last_read_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (user_id, room_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    INDEX idx_room_read_offsets_user_id (user_id)
);

-- Room events (system events like user joined, left, room name changed)
CREATE TABLE IF NOT EXISTS room_events (
    event_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    after_message_id BIGINT NULL,
    event_text VARCHAR(512) NOT NULL,
    created_at DATETIME(6) DEFAULT (UTC_TIMESTAMP(6)),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    INDEX idx_events_room_after (room_id, after_message_id)
);

-- ===============================
-- MESSAGES AND TRANSLATIONS
-- ===============================

-- Messages table
CREATE TABLE IF NOT EXISTS messages (
    message_id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    room_seq BIGINT NOT NULL,
    sender_user_id BIGINT NOT NULL,
    body MEDIUMTEXT,
    created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    deleted_text VARCHAR(255) NULL,
    metadata JSON NULL,
    PRIMARY KEY (message_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_messages_room_seq (room_id, room_seq),
    CONSTRAINT chk_deleted_text_required
        CHECK ((is_deleted = 0 AND deleted_text IS NULL) OR (is_deleted = 1 AND deleted_text IS NOT NULL))
);

-- Message translations (multi-language support)
CREATE TABLE IF NOT EXISTS message_translations (
    translation_id BIGINT NOT NULL AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    japanese_text TEXT,
    vietnamese_text TEXT,
    indonesian_text TEXT,
    tagalog_text TEXT,
    created_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
    PRIMARY KEY (translation_id),
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    UNIQUE INDEX idx_message_translations_message_id (message_id)
);

-- Message images (attached images to messages)
CREATE TABLE IF NOT EXISTS message_images (
    image_id BIGINT NOT NULL AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    image_key VARCHAR(512) NOT NULL,
    original_name VARCHAR(255) NULL,
    order_no INT NOT NULL DEFAULT 1,
    presigned_url TEXT NULL,
    presigned_url_expires_at DATETIME NULL,
    PRIMARY KEY (image_id),
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    INDEX idx_message_images_message_id (message_id)
);

-- Review texts (user saved messages for study/review)
CREATE TABLE IF NOT EXISTS review_texts (
    review_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    message_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    review_text TEXT,
    status ENUM('unmemorized', 'memorized') NOT NULL DEFAULT 'unmemorized',
    registered_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)),
    updated_at DATETIME(6) NOT NULL DEFAULT (UTC_TIMESTAMP(6)) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ===============================
-- CANNED MESSAGES (QUICK REPLIES)
-- ===============================

-- System canned messages (predefined by system)
CREATE TABLE IF NOT EXISTS system_canned_message (
   canned_id BIGINT AUTO_INCREMENT PRIMARY KEY,
   japanese_text TEXT,
   vietnamese_text TEXT,
   indonesian_text TEXT,
   tagalog_text TEXT,
   group_type ENUM('あいさつ', '報告', '生活') NOT NULL
);

-- User's custom temporary canned messages
CREATE TABLE IF NOT EXISTS my_temp_canned_message (
    canned_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    group_type VARCHAR(50) NOT NULL DEFAULT 'my Temp',
    created_at DATETIME DEFAULT (UTC_TIMESTAMP(6)),
    position INT,
    japanese_text TEXT,
    native_text TEXT,
    CONSTRAINT fk_my_temp_user FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- Recently used canned messages tracking
CREATE TABLE IF NOT EXISTS recent_canned_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    system_canned_id BIGINT NULL,
    my_temp_canned_id BIGINT NULL,
    used_at DATETIME DEFAULT (UTC_TIMESTAMP(6)),
    is_system BOOLEAN NOT NULL DEFAULT 0,
    CONSTRAINT fk_recent_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_recent_temp FOREIGN KEY (my_temp_canned_id)
        REFERENCES my_temp_canned_message(canned_id) ON DELETE CASCADE,
    CONSTRAINT chk_canned_source CHECK (
        (system_canned_id IS NOT NULL AND my_temp_canned_id IS NULL AND is_system = 1)
        OR (system_canned_id IS NULL AND my_temp_canned_id IS NOT NULL AND is_system = 0)
    )
);

-- ===============================
-- DATA POPULATION SCRIPTS
-- ===============================

-- Populate room_read_offsets for existing room members
-- This ensures all existing room members have read offset tracking
INSERT INTO room_read_offsets (user_id, room_id, last_read_message_room_seq, last_read_at)
SELECT
    rm.user_id,
    rm.room_id,
    r.last_room_seq,
    CURRENT_TIMESTAMP(6)
FROM room_members rm
INNER JOIN rooms r ON rm.room_id = r.room_id
WHERE NOT EXISTS (
    SELECT 1
    FROM room_read_offsets rro
    WHERE rro.user_id = rm.user_id
    AND rro.room_id = rm.room_id
);

-- Update existing users with romanized names if empty
UPDATE users
SET romanized_name = CONCAT(first_name, ' ', last_name)
WHERE romanized_name = '';

-- Update deleted messages with proper format (firstname lastname がメッセージを削除しました)
UPDATE messages m
JOIN users u ON m.sender_user_id = u.user_id
SET m.deleted_text = CONCAT(u.first_name, ' ', u.last_name, ' がメッセージを削除しました')
WHERE m.is_deleted = 1 AND m.deleted_text IS NULL;

-- ===============================
-- INDEXES SUMMARY
-- ===============================
-- users: PRIMARY KEY (user_id), UNIQUE (email)
-- user_tokens: PRIMARY KEY (token_id), FK (user_id)
-- rooms: PRIMARY KEY (room_id)
-- room_members: PRIMARY KEY (user_id, room_id), idx_room_id, idx_user_id
-- room_read_offsets: PRIMARY KEY (user_id, room_id), idx_room_read_offsets_user_id
-- room_events: PRIMARY KEY (event_id), idx_events_room_after (room_id, after_message_id)
-- messages: PRIMARY KEY (message_id), idx_messages_room_seq (room_id, room_seq)
-- message_translations: PRIMARY KEY (translation_id), UNIQUE idx_message_translations_message_id (message_id)
-- message_images: PRIMARY KEY (image_id), idx_message_images_message_id (message_id)
-- review_texts: PRIMARY KEY (review_id), FK (message_id, user_id)
-- system_canned_message: PRIMARY KEY (canned_id)
-- my_temp_canned_message: PRIMARY KEY (canned_id), FK (user_id)
-- recent_canned_message: PRIMARY KEY (id), FK (user_id, my_temp_canned_id)

-- ===============================
-- CONSTRAINTS SUMMARY
-- ===============================
-- 1. Foreign Key Constraints: All child tables properly reference parent tables with ON DELETE CASCADE
-- 2. Check Constraints:
--    - messages.chk_deleted_text_required: Ensures deleted_text is NULL when is_deleted=0 and NOT NULL when is_deleted=1
--    - recent_canned_message.chk_canned_source: Ensures only one type of canned message is referenced (system OR temp)
-- 3. Unique Constraints:
--    - users.email: Ensures email uniqueness
--    - message_translations.message_id: One translation record per message

-- ===============================
-- ENUM VALUES
-- ===============================
-- users.native_language: 'ja', 'vi', 'id', 'tl'
-- users.status: 'active', 'inactive'
-- system_canned_message.group_type: 'あいさつ', '報告', '生活'
-- review_texts.status: 'unmemorized', 'memorized'

-- ===============================
-- NOTES
-- ===============================
-- 1. All timestamps use UTC_TIMESTAMP(6) for consistency across timezones
-- 2. Presigned URLs are cached in database with expiration times for S3 objects
-- 3. Soft delete is implemented for messages using is_deleted flag
-- 4. Room sequence (room_seq) provides message ordering within rooms
-- 5. Member count is denormalized in rooms table for performance
-- 6. Deleted messages display custom text format: "firstname lastname がメッセージを削除しました"

