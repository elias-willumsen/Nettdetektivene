ALTER TABLE official_notes ADD COLUMN task_progress_id BINARY(16);

ALTER TABLE official_notes ADD FOREIGN KEY (task_progress_id) REFERENCES task_progress(task_progress_id);