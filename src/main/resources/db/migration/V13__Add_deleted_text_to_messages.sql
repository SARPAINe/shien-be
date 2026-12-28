-- Add deleted_text column to messages table
ALTER TABLE messages ADD COLUMN deleted_text VARCHAR(255) NULL;

-- Ensure all non-deleted messages have NULL deleted_text
UPDATE messages
SET deleted_text = NULL
WHERE is_deleted = 0;

-- Update existing deleted messages with default text using user's first and last name
UPDATE messages m
JOIN users u ON m.sender_user_id = u.user_id
SET m.deleted_text = CONCAT(u.first_name, ' ', u.last_name, ' がメッセージを削除しました')
WHERE m.is_deleted = 1;

-- Add constraint: deleted_text cannot be null when is_deleted is true
-- This constraint is added after updating existing data to avoid violation
ALTER TABLE messages ADD CONSTRAINT chk_deleted_text_required
    CHECK ((is_deleted = 0 AND deleted_text IS NULL) OR (is_deleted = 1 AND deleted_text IS NOT NULL));

