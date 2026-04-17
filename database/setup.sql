USE sandbox_db;

CREATE TABLE user (
    username VARCHAR(31) PRIMARY KEY,
    _password VARCHAR(100) NOT NULL,
    firstName VARCHAR(130) NOT NULL,
    lastName VARCHAR(130) NOT NULL,
    _role VARCHAR(5) NOT NULL
    progression INT NOT NULL,
    score INT NOT NULL,
    question_repeats INT NOT NULL,
);

CREATE TABLE school (
    id INT PRIMARY KEY AUTO_INCREMENT,
    school_name VARCHAR(100),
)

CREATE TABLE classroom (
    id INT PRIMARY KEY AUTO_INCREMENT,
    classroom_name VARCHAR,
    total_score INT
)

CREATE TABLE user_school_connector(
    user_fk VARCHAR(31) ON DELETE SET NULL,
    school_fk VARCHAR(31) ON DELETE SET NULL,
    FOREIGN KEY (user_fk) REFERENCES user(username),
    FOREIGN KEY (school_fk) REFERENCES school(id)
)

CREATE TABLE user_classroom_connector(
    user_fk VARCHAR(31) ON DELETE SET NULL,
    classroom_fk VARCHAR(31) ON DELETE SET NULL,
    FOREIGN KEY (user_fk) REFERENCES user(username),
    FOREIGN KEY (classroom_fk) REFERENCES classroom(id)
)

CREATE TABLE avatar(
    id INT PRIMARY KEY,
    user_fk VARCHAR(31) ON DELETE SET NULL,
    FOREIGN KEY (user_fk) REFERENCES user(username),
)