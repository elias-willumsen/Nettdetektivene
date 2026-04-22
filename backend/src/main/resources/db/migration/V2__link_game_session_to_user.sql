ALTER TABLE game_session
ADD COLUMN username VARCHAR(50) NULL;

ALTER TABLE game_session
ADD CONSTRAINT fk_game_session_user
FOREIGN KEY (username) REFERENCES users(username);

ALTER TABLE game_session
ADD CONSTRAINT uk_game_session_username
UNIQUE (username);