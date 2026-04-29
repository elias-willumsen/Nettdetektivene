INSERT INTO user_avatars (
    id,
    username,
    gender,
    skin_color,
    hair_color,
    eye_color,
    clothing_color,
    display_name
)
SELECT
    UUID_TO_BIN(UUID()),
    users.username,
    'Jente',
    '#f6d347',
    '#3d2900',
    '#29c4dc',
    '#5d55d2',
    users.username
FROM users
LEFT JOIN user_avatars
    ON user_avatars.username = users.username
WHERE user_avatars.username IS NULL;

INSERT INTO user_avatar_unlocked_assets (username, asset_id)
SELECT
    users.username,
    avatar_assets.id
FROM users
JOIN avatar_assets
    ON avatar_assets.asset_key = 'hatt'
LEFT JOIN user_avatar_unlocked_assets unlocked
    ON unlocked.username = users.username
   AND unlocked.asset_id = avatar_assets.id
WHERE unlocked.username IS NULL;