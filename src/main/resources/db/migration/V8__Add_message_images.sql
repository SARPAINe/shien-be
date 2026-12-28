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
