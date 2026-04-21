INSERT INTO schools (
    school_id,
    school_name,
    created_at,
    updated_at
) VALUES (
             '123e4567-e89b-12d3-a456-426614174000',
             'St. Olav videregående skole',
             CURRENT_TIMESTAMP,
             CURRENT_TIMESTAMP
         );

INSERT INTO users (
    username,
    password_hash,
    first_name,
    last_name,
    user_role,
    school_id,
    score,
    question_repeats,
    created_at,
    updated_at,
    active
) VALUES (
             'okmartin',
             '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
             'Oscar',
             'Martin',
             'TEACHER',
             '123e4567-e89b-12d3-a456-426614174000',
             0,
             0,
             CURRENT_TIMESTAMP,
             CURRENT_TIMESTAMP,
             true
         );

INSERT INTO refresh_tokens (
    id,
    user_id,
    token_hash,
    expires_at,
    created_at,
    revoked,
    revoked_at
) VALUES (
             RANDOM_UUID(),
             'okmartin',
             'some-hash',
             DATEADD('HOUR', 1, CURRENT_TIMESTAMP),
             CURRENT_TIMESTAMP,
             false,
             null
         );