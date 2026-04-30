ALTER TABLE private_notes
    ADD FOREIGN KEY (stop_point_progress_id)
        REFERENCES stop_point_progress(stop_point_progress_id);