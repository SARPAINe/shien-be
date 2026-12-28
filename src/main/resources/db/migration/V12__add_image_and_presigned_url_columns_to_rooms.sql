DELIMITER $$

CREATE PROCEDURE update_rooms_table()
BEGIN
    -- Add image_key column if it does not exist
    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE table_schema = 'shien_dev'
          AND table_name = 'rooms'
          AND column_name = 'image_key'
    ) THEN
ALTER TABLE rooms
    ADD COLUMN image_key VARCHAR(255) NULL AFTER metadata;
END IF;

    -- Add presigned_url column if it does not exist
    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE table_schema = 'shien_dev'
          AND table_name = 'rooms'
          AND column_name = 'presigned_url'
    ) THEN
ALTER TABLE rooms
    ADD COLUMN presigned_url TEXT NULL AFTER image_key;
END IF;

    -- Add presigned_url_expires_at column if it does not exist
    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE table_schema = 'shien_dev'
          AND table_name = 'rooms'
          AND column_name = 'presigned_url_expires_at'
    ) THEN
ALTER TABLE rooms
    ADD COLUMN presigned_url_expires_at DATETIME(6) NULL AFTER presigned_url;
END IF;

END $$

DELIMITER ;

CALL update_rooms_table();
DROP PROCEDURE update_rooms_table;
