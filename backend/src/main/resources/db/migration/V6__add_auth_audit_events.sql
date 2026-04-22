CREATE TABLE auth_audit_events (
    id BINARY(16) NOT NULL PRIMARY KEY,
    username VARCHAR(31) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    details VARCHAR(500),
    occurred_at TIMESTAMP NOT NULL
);
