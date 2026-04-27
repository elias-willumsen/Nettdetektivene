CREATE TABLE user_avatar_unlocked_assets (
    username VARCHAR(31) NOT NULL,
    asset_id BINARY(16) NOT NULL,
    unlocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (username, asset_id),
    CONSTRAINT fk_user_avatar_unlocked_assets_user
        FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE,
    CONSTRAINT fk_user_avatar_unlocked_assets_asset
        FOREIGN KEY (asset_id) REFERENCES avatar_assets(id) ON DELETE CASCADE
);

CREATE INDEX idx_user_avatar_unlocked_assets_asset_id
    ON user_avatar_unlocked_assets(asset_id);

INSERT INTO avatar_asset_types (id, type_name)
SELECT UUID_TO_BIN('00000000-0000-0000-0000-000000000034'), 'object'
WHERE NOT EXISTS (
    SELECT 1
    FROM avatar_asset_types
    WHERE type_name = 'object'
);

INSERT INTO avatar_assets (
    id,
    asset_type_id,
    asset_key,
    asset_name,
    asset_url,
    is_active,
    sort_order
)
SELECT
    UUID_TO_BIN('00000000-0000-0000-0000-000000000047'),
    asset_type.id,
    'hatt',
    'Hatt',
    NULL,
    TRUE,
    1
FROM avatar_asset_types asset_type
WHERE asset_type.type_name = 'object'
  AND NOT EXISTS (
      SELECT 1
      FROM avatar_assets
      WHERE asset_key = 'hatt'
  );

INSERT INTO user_avatar_unlocked_assets (username, asset_id)
SELECT
    users.username,
    avatar_assets.id
FROM users
JOIN avatar_assets
    ON avatar_assets.asset_key = 'hatt'
WHERE NOT EXISTS (
    SELECT 1
    FROM user_avatar_unlocked_assets unlocked
    WHERE unlocked.username = users.username
      AND unlocked.asset_id = avatar_assets.id
);