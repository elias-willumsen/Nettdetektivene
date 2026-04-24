INSERT INTO schools (
    school_id,
    school_name,
    created_at,
    updated_at
) VALUES (
             X'123E4567E89B12D3A456426614174000',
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
             X'123E4567E89B12D3A456426614174000',
             0,
             0,
             CURRENT_TIMESTAMP,
             CURRENT_TIMESTAMP,
             true
         );

INSERT INTO refresh_tokens (
    id,
    username,
    token_hash,
    expires_at,
    created_at,
    revoked,
    revoked_at
) VALUES (
             X'223E4567E89B12D3A456426614174000',
             'okmartin',
             'some-hash',
             DATEADD('HOUR', 1, CURRENT_TIMESTAMP),
             CURRENT_TIMESTAMP,
             false,
             null
         );
