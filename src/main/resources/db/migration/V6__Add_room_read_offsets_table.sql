-- ===============================
-- Room Read Offsets Schema
-- ===============================

CREATE TABLE IF NOT EXISTS room_read_offsets (
    user_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    last_read_message_room_seq BIGINT NOT NULL,
    last_read_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (user_id, room_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    INDEX idx_room_read_offsets_user_id (user_id)
);