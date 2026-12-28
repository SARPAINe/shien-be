CREATE TABLE IF NOT EXISTS message_translations (
    translation_id BIGINT NOT NULL AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    japanese_text TEXT,
    vietnamese_text TEXT,
    indonesian_text TEXT,
    tagalog_text TEXT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (translation_id),
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    UNIQUE INDEX idx_message_translations_message_id (message_id)
);

