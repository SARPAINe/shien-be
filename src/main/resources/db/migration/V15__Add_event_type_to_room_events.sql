-- Add event_type column
ALTER TABLE room_events
    ADD COLUMN event_type VARCHAR(50) NULL AFTER after_message_id;

-- Set default values for existing rows
UPDATE room_events
SET event_type = CASE
                     WHEN event_text LIKE 'added' THEN 'MEMBER_ADDED'
                     WHEN event_text LIKE 'left' THEN 'MEMBER_LEFT'
                     WHEN event_text LIKE 'updated' THEN 'ROOM_NAME_UPDATED'
    END
WHERE event_type IS NULL;