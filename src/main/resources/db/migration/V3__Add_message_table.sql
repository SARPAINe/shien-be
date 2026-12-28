CREATE TABLE IF NOT EXISTS messages (
    message_id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    room_seq BIGINT NOT NULL,
    sender_user_id BIGINT NOT NULL,
    body MEDIUMTEXT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    metadata JSON NULL,
    PRIMARY KEY (message_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_messages_room_seq (room_id, room_seq)
);