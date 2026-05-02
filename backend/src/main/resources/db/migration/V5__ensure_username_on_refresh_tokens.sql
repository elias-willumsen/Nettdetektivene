ALTER TABLE refresh_tokens
    ADD COLUMN username VARCHAR(31) NULL;

ALTER TABLE refresh_tokens
    ADD CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (username) REFERENCES users(username);
