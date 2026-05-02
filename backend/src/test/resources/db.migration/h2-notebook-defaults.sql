ALTER TABLE private_notes ADD COLUMN IF NOT EXISTS stop_point_progress_id BINARY(16);
ALTER TABLE official_notes ADD COLUMN IF NOT EXISTS task_progress_id BINARY(16);