ALTER TABLE user_avatars
    ADD COLUMN display_name VARCHAR(31) NULL;

UPDATE user_avatars
SET display_name = username
WHERE display_name IS NULL OR display_name = '';

ALTER TABLE user_avatars
    MODIFY COLUMN display_name VARCHAR(31) NOT NULL;