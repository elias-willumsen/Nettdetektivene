CREATE TABLE users (
                       username VARCHAR(31) PRIMARY KEY,
                       password_hash VARCHAR(255) NOT NULL,
                       first_name VARCHAR(130) NOT NULL,
                       last_name VARCHAR(130) NOT NULL,
                       user_role VARCHAR(20) NOT NULL,
                       score INT NOT NULL DEFAULT 0,
                       question_repeats INT NOT NULL DEFAULT 0,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE schools (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         school_name VARCHAR(100) NOT NULL UNIQUE,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE classrooms (
                            id INT PRIMARY KEY AUTO_INCREMENT,
                            school_id INT NOT NULL,
                            classroom_name VARCHAR(100) NOT NULL,
                            total_score INT NOT NULL DEFAULT 0,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT uq_classroom_per_school UNIQUE (school_id, classroom_name),
                            CONSTRAINT fk_classrooms_school
                                FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE
);

CREATE TABLE user_school_connector (
                                       user_id VARCHAR(31) NOT NULL,
                                       school_id INT NOT NULL,
                                       joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       PRIMARY KEY (user_id, school_id),
                                       CONSTRAINT fk_user_school_user
                                           FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE,
                                       CONSTRAINT fk_user_school_school
                                           FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE
);

CREATE TABLE user_classroom_connector (
                                          user_id VARCHAR(31) NOT NULL,
                                          classroom_id INT NOT NULL,
                                          joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          PRIMARY KEY (user_id, classroom_id),
                                          CONSTRAINT fk_user_classroom_user
                                              FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE,
                                          CONSTRAINT fk_user_classroom_classroom
                                              FOREIGN KEY (classroom_id) REFERENCES classrooms(id) ON DELETE CASCADE
);

CREATE TABLE user_avatars (
                              id INT PRIMARY KEY AUTO_INCREMENT,
                              user_id VARCHAR(32) NOT NULL UNIQUE,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              CONSTRAINT fk_user_avatars_user
                                  FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE
);

CREATE TABLE avatar_asset_types (
                                    id INT PRIMARY KEY AUTO_INCREMENT,
                                    type_name VARCHAR(50) NOT NULL UNIQUE,
                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE avatar_assets (
                               id INT PRIMARY KEY AUTO_INCREMENT,
                               asset_type_id INT NOT NULL,
                               asset_key VARCHAR(100) NOT NULL UNIQUE,
                               asset_name VARCHAR(100),
                               asset_url VARCHAR(255),
                               is_active BOOLEAN NOT NULL DEFAULT TRUE,
                               sort_order INT NOT NULL DEFAULT 0,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT uq_avatar_asset_id_type UNIQUE (id, asset_type_id),
                               CONSTRAINT uq_avatar_asset_type_key UNIQUE (asset_type_id, asset_key),
                               CONSTRAINT fk_avatar_assets_type
                                   FOREIGN KEY (asset_type_id) REFERENCES avatar_asset_types(id) ON DELETE CASCADE
);

CREATE TABLE user_avatar_asset_selection (
                                             avatar_id INT NOT NULL,
                                             asset_type_id INT NOT NULL,
                                             asset_id INT NOT NULL,
                                             selected_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                             PRIMARY KEY (avatar_id, asset_type_id),
                                             CONSTRAINT fk_avatar_selection_avatar
                                                 FOREIGN KEY (avatar_id) REFERENCES user_avatars(id) ON DELETE CASCADE,
                                             CONSTRAINT fk_avatar_selection_type
                                                 FOREIGN KEY (asset_type_id) REFERENCES avatar_asset_types(id) ON DELETE CASCADE,
                                             CONSTRAINT fk_avatar_selection_asset_type_match
                                                 FOREIGN KEY (asset_id, asset_type_id)
                                                     REFERENCES avatar_assets(id, asset_type_id)
                                                     ON DELETE CASCADE
);

CREATE TABLE path_stops (
                            id INT PRIMARY KEY AUTO_INCREMENT,
                            title VARCHAR(60) NOT NULL,
                            description_text VARCHAR(255),
                            sort_order INT NOT NULL DEFAULT 0,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            CONSTRAINT uq_path_stops_title UNIQUE (title)
);

CREATE TABLE levels (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        stop_id INT NOT NULL,
                        title VARCHAR(60) NOT NULL,
                        description_text VARCHAR(255),
                        sort_order INT NOT NULL DEFAULT 0,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        CONSTRAINT uq_levels_per_stop UNIQUE (stop_id, title),
                        CONSTRAINT fk_levels_stop
                            FOREIGN KEY (stop_id) REFERENCES path_stops(id) ON DELETE CASCADE
);

CREATE TABLE official_notes (
                                id INT PRIMARY KEY AUTO_INCREMENT,
                                level_id INT NOT NULL,
                                title VARCHAR(50) NOT NULL,
                                content TEXT NOT NULL,
                                sort_order INT NOT NULL DEFAULT 0,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                CONSTRAINT fk_official_notes_level
                                    FOREIGN KEY (level_id) REFERENCES levels(id) ON DELETE CASCADE
);

CREATE TABLE unlocked_notes (
                                user_id VARCHAR(31) NOT NULL,
                                note_id INT NOT NULL,
                                unlocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                PRIMARY KEY (user_id, note_id),
                                CONSTRAINT fk_unlocked_notes_user
                                    FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE,
                                CONSTRAINT fk_unlocked_notes_note
                                    FOREIGN KEY (note_id) REFERENCES official_notes(id) ON DELETE CASCADE
);

CREATE TABLE private_notes (
                               id INT PRIMARY KEY AUTO_INCREMENT,
                               user_id VARCHAR(32) NOT NULL,
                               stop_id INT NOT NULL,
                               title VARCHAR(50) NOT NULL,
                               content TEXT,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                               CONSTRAINT fk_private_notes_user
                                   FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE,
                               CONSTRAINT fk_private_notes_stop
                                   FOREIGN KEY (stop_id) REFERENCES path_stops(id) ON DELETE CASCADE
);

CREATE TABLE completed_stops (
                                 user_id VARCHAR(32) NOT NULL,
                                 stop_id INT NOT NULL,
                                 completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 PRIMARY KEY (user_id, stop_id),
                                 CONSTRAINT fk_completed_stops_user
                                     FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE,
                                 CONSTRAINT fk_completed_stops_stop
                                     FOREIGN KEY (stop_id) REFERENCES path_stops(id) ON DELETE CASCADE
);

CREATE TABLE completed_levels (
                                  user_id VARCHAR(32) NOT NULL,
                                  level_id INT NOT NULL,
                                  completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  PRIMARY KEY (user_id, level_id),
                                  CONSTRAINT fk_completed_levels_user
                                      FOREIGN KEY (user_id) REFERENCES users(username) ON DELETE CASCADE,
                                  CONSTRAINT fk_completed_levels_level
                                      FOREIGN KEY (level_id) REFERENCES levels(id) ON DELETE CASCADE
);

<<<<<<< Updated upstream
||||||| Stash base
CREATE TABLE censored_words (
    id INT PRIMARY KEY AUTO_INCREMENT,
    word VARCHAR(31) NOT NULL
);

=======
CREATE TABLE censored_words (
                                id INT PRIMARY KEY AUTO_INCREMENT,
                                word VARCHAR(31) NOT NULL
);

-- Creates indexes for faster lookup. Only for convenience.
>>>>>>> Stashed changes
CREATE INDEX idx_classrooms_school_id ON classrooms(school_id);

CREATE INDEX idx_user_school_school_id ON user_school_connector(school_id);
CREATE INDEX idx_user_classroom_classroom_id ON user_classroom_connector(classroom_id);

CREATE INDEX idx_avatar_assets_type_sort ON avatar_assets(asset_type_id, sort_order);

CREATE INDEX idx_levels_stop_sort ON levels(stop_id, sort_order);
CREATE INDEX idx_official_notes_level_sort ON official_notes(level_id, sort_order);
CREATE INDEX idx_path_stops_sort ON path_stops(sort_order);

CREATE INDEX idx_private_notes_user_stop ON private_notes(user_id, stop_id);
CREATE INDEX idx_completed_levels_level_id ON completed_levels(level_id);
CREATE INDEX idx_completed_stops_stop_id ON completed_stops(stop_id);
CREATE INDEX idx_unlocked_notes_note_id ON unlocked_notes(note_id);