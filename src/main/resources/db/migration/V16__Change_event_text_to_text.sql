-- Change event_text column type from VARCHAR(65535) to TEXT in room_events table
ALTER TABLE room_events MODIFY COLUMN event_text TEXT NOT NULL;
