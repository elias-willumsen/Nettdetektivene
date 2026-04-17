USE sandbox_db;

CREATE TABLE users (
    username VARCHAR(31) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    first_name VARCHAR(130) NOT NULL,
    last_name VARCHAR(130) NOT NULL,
    user_role VARCHAR(20) NOT NULL,
    score INT NOT NULL DEFAULT 0,
    question_repeats INT NOT NULL DEFAULT 0
);

CREATE TABLE schools (
    id INT PRIMARY KEY AUTO_INCREMENT,
    school_name VARCHAR(100) NOT NULL
);

CREATE TABLE classrooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    classroom_name VARCHAR(100) NOT NULL,
    total_score INT NOT NULL DEFAULT 0
);

CREATE TABLE user_school_connector (
    user_fk VARCHAR(31),
    school_fk INT,
    PRIMARY KEY (user_fk, school_fk),
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE CASCADE,
    FOREIGN KEY (school_fk) REFERENCES schools(id) ON DELETE CASCADE
);

CREATE TABLE user_classroom_connector (
    user_fk VARCHAR(31),
    classroom_fk INT,
    PRIMARY KEY (user_fk, classroom_fk),
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE CASCADE,
    FOREIGN KEY (classroom_fk) REFERENCES classrooms(id) ON DELETE CASCADE
);

CREATE TABLE avatars (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_fk VARCHAR(31),
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE SET NULL
);

CREATE TABLE path_stops (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(60) NOT NULL,
    description_text VARCHAR(255)
);

CREATE TABLE levels (
    id INT PRIMARY KEY AUTO_INCREMENT,
    stop_id INT NOT NULL,
    title VARCHAR(60) NOT NULL,
    description_text VARCHAR(255),
    FOREIGN KEY (stop_id) REFERENCES path_stops(id) ON DELETE CASCADE
);

CREATE TABLE official_notes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    level_id INT NOT NULL UNIQUE,
    title VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    FOREIGN KEY (level_id) REFERENCES levels(id) ON DELETE CASCADE
);

CREATE TABLE unlocked_notes (
    user_fk VARCHAR(31),
    note_id INT,
    unlocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_fk, note_id),
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE CASCADE,
    FOREIGN KEY (note_id) REFERENCES official_notes(id) ON DELETE CASCADE
);

CREATE TABLE private_notes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_fk VARCHAR(31) NOT NULL,
    stop_id INT NOT NULL,
    title VARCHAR(50) NOT NULL,
    content TEXT,
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE CASCADE,
    FOREIGN KEY (stop_id) REFERENCES path_stops(id) ON DELETE CASCADE
);

CREATE TABLE completed_stops (
    user_fk VARCHAR(31),
    stop_id INT,
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_fk, stop_id),
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE CASCADE,
    FOREIGN KEY (stop_id) REFERENCES path_stops(id) ON DELETE CASCADE
);

CREATE TABLE completed_levels (
    user_fk VARCHAR(31),
    level_id INT,
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_fk, level_id),
    FOREIGN KEY (user_fk) REFERENCES users(username) ON DELETE CASCADE,
    FOREIGN KEY (level_id) REFERENCES levels(id) ON DELETE CASCADE
);