ALTER TABLE stop_point_progress
    ADD COLUMN stop_point_progress_id BINARY(16) NULL FIRST;

UPDATE stop_point_progress
SET stop_point_progress_id = UUID_TO_BIN(UUID())
WHERE stop_point_progress_id IS NULL;

ALTER TABLE stop_point_progress
    MODIFY COLUMN stop_point_progress_id BINARY(16) NOT NULL;

ALTER TABLE stop_point_progress
    ADD PRIMARY KEY (stop_point_progress_id);