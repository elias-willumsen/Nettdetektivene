CREATE TABLE task_progress (
    task_progress_id BINARY(16) PRIMARY KEY,
    task_number INT NOT NULL,
    unlocked BOOLEAN NOT NULL DEFAULT FALSE,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    stop_point_progress_id BINARY(16) NOT NULL,
    FOREIGN KEY (stop_point_progress_id) REFERENCES stop_point_progress(stop_point_progress_id)
);