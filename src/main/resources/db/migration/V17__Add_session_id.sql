-- Step 1: Add nullable column
ALTER TABLE users
    ADD COLUMN session_id CHAR(36) NULL;

-- Step 2: Populate UUID for existing users
UPDATE users
SET session_id = UUID()
WHERE session_id IS NULL;

-- Step 3: Make column NOT NULL
ALTER TABLE users
    MODIFY COLUMN session_id CHAR(36) NOT NULL;
