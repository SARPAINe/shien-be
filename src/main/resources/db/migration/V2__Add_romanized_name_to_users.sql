-- ===============================
-- Add romanized_name column to users table
-- ===============================

-- Add romanized_name column after last_name
ALTER TABLE users
ADD COLUMN romanized_name VARCHAR(100) NOT NULL DEFAULT '' AFTER last_name;

-- Update existing users with a default romanized name (first_name + last_name)
UPDATE users
SET romanized_name = CONCAT(first_name, ' ', last_name)
WHERE romanized_name = '';

