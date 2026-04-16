USE sandbox_db;

CREATE TABLE user (
    username VARCHAR(31) UNIQUE PRIMARY KEY,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE pupil (
    username VARCHAR(31) UNIQUE,
    school VARCHAR(100) NOT NULL,
    class VARCHAR(10),
    year INT
);

CREATE TABLE school (
    school_name VARCHAR(100) PRIMARY KEY
)
