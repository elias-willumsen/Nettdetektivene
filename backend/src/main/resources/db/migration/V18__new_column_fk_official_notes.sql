ALTER TABLE official_notes ADD COLUMN task_progress_id;

ALTER TABLE official_notes ADD FOREIGN KEY (task_progress_id) REFERENCES task_progress(id);