ALTER TABLE user_avatars
    ADD COLUMN display_name VARCHAR(31) NULL;

UPDATE user_avatars
SET display_name = username
WHERE display_name IS NULL OR display_name = '';

ALTER TABLE user_avatars
    ALTER COLUMN display_name TYPE VARCHAR(31);

ALTER TABLE user_avatars
    ALTER COLUMN display_name SET NOT NULL;
