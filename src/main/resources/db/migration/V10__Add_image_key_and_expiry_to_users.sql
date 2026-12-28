DELIMITER $$

CREATE PROCEDURE update_users_table()
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE table_schema = 'shien_dev'
          AND table_name = 'users'
          AND column_name = 'image_key'
    ) THEN
ALTER TABLE users
    MODIFY COLUMN avatar_url TEXT,
    ADD COLUMN image_key VARCHAR(512) AFTER avatar_url;
END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE table_schema = 'shien_dev'
          AND table_name = 'users'
          AND column_name = 'presigned_url_expires_at'
    ) THEN
ALTER TABLE users
    ADD COLUMN presigned_url_expires_at DATETIME AFTER image_key;
END IF;
END $$

DELIMITER ;

CALL update_users_table();
DROP PROCEDURE update_users_table;
