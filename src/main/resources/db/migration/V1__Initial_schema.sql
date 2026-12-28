-- ===============================
-- Initial Database Schema
-- ===============================

-- Users table
CREATE TABLE IF NOT EXISTS users (
  user_id BIGINT NOT NULL AUTO_INCREMENT,
  first_name VARCHAR(50) NOT NULL,
  last_name VARCHAR(50) NOT NULL,
  email VARCHAR(100) UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  avatar_url VARCHAR(255),
  native_language ENUM('ja', 'vi', 'id', 'tl') NOT NULL DEFAULT 'ja',
  status ENUM('active', 'inactive') NOT NULL DEFAULT 'active',
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS user_tokens (
  token_id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  refresh_token VARCHAR(512) NOT NULL,
  issued_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  expires_at DATETIME(6) NOT NULL,
  is_revoked BOOLEAN DEFAULT FALSE,
  PRIMARY KEY (token_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Rooms table
CREATE TABLE IF NOT EXISTS rooms (
  room_id BIGINT NOT NULL AUTO_INCREMENT,
  room_name VARCHAR(100) NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  last_message_id BIGINT,
  last_message_at DATETIME(6) NULL,
  last_room_seq BIGINT NOT NULL DEFAULT 0,
  message_count BIGINT NOT NULL DEFAULT 0,
  member_count INT NOT NULL DEFAULT 0,
  metadata VARCHAR(100) NULL,
  PRIMARY KEY (room_id)
);

CREATE TABLE IF NOT EXISTS room_members (
  user_id BIGINT NOT NULL,
  room_id BIGINT NOT NULL,
  joined_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (user_id, room_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
  INDEX idx_room_id (room_id),
  INDEX idx_user_id (user_id)
);

-- system_canned_message
CREATE TABLE IF NOT EXISTS system_canned_message (
   canned_id BIGINT AUTO_INCREMENT PRIMARY KEY,
   japanese_text TEXT,
   vietnamese_text TEXT,
   indonesian_text TEXT,
   tagalog_text TEXT,
   group_type ENUM('あいさつ', '報告', '生活') NOT NULL
);

-- my_temp_canned_message
CREATE TABLE IF NOT EXISTS my_temp_canned_message (
    canned_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    group_type VARCHAR(50) NOT NULL DEFAULT 'my Temp',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    position INT,
    japanese_text TEXT,
    native_text TEXT,
    CONSTRAINT fk_my_temp_user FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- recent_canned_message
CREATE TABLE IF NOT EXISTS recent_canned_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    system_canned_id BIGINT NULL,
    my_temp_canned_id BIGINT NULL,
    used_at DATETIME DEFAULT CURRENT_TIMESTAMP,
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

