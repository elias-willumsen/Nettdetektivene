ALTER TABLE official_notes
    ADD COLUMN task_progress_id BINARY(16) NOT NULL DEFAULT X'00000000000000011111111111111111';

ALTER TABLE official_notes
    ADD CONSTRAINT fk_official_notes_task_progress
        FOREIGN KEY (task_progress_id)
            REFERENCES levels(id);

