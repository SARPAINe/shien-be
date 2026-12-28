CREATE TABLE IF NOT EXISTS room_events (
    event_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    after_message_id BIGINT NULL,
    event_text VARCHAR(512) NOT NULL,
    created_at DATETIME(6) DEFAULT (UTC_TIMESTAMP(6)),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    INDEX idx_events_room_after (room_id, after_message_id)
);