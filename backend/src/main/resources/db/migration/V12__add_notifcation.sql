START TRANSACTION;

CREATE TABLE notification (
    id BINARY(16) PRIMARY KEY,
    sender VARCHAR(31) NOT NULL,
    message VARCHAR(500),

    FOREIGN KEY (sender) REFERENCES users(username)
);

COMMIT;