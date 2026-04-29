ALTER TABLE stop_point_progress
    ADD COLUMN sequence_number INT NOT NULL;

ALTER TABLE stop_point_progress
    ADD COLUMN game_session_id BINARY(16) NOT NULL;

ALTER TABLE stop_point_progress
    ADD CONSTRAINT fk_stop_point_progress_game_session
        FOREIGN KEY (game_session_id)
            REFERENCES game_session(game_session_id)
            ON DELETE CASCADE;
