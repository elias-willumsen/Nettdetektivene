ALTER TABLE game_session
    ALTER COLUMN status VARCHAR(20) NOT NULL;

ALTER TABLE game_session
    ADD CONSTRAINT chk_game_session_status
        CHECK (status IN ('COMPLETED', 'IN_PROGRESS', 'NOT_STARTED'));
