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
    X'00000000000000000000000000000048',
    asset_type.id,
    'glasses',
    'Briller',
    NULL,
    TRUE,
    2
FROM avatar_asset_types asset_type
WHERE asset_type.type_name = 'object'
  AND NOT EXISTS (
      SELECT 1
      FROM avatar_assets
      WHERE asset_key = 'glasses'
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
    X'00000000000000000000000000000049',
    asset_type.id,
    'medal',
    'Medalje',
    NULL,
    TRUE,
    3
FROM avatar_asset_types asset_type
WHERE asset_type.type_name = 'object'
  AND NOT EXISTS (
      SELECT 1
      FROM avatar_assets
      WHERE asset_key = 'medal'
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
    X'00000000000000000000000000000050',
    asset_type.id,
    'detective_hat',
    'Detektivhatt',
    NULL,
    TRUE,
    4
FROM avatar_asset_types asset_type
WHERE asset_type.type_name = 'object'
  AND NOT EXISTS (
      SELECT 1
      FROM avatar_assets
      WHERE asset_key = 'detective_hat'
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
    X'00000000000000000000000000000051',
    asset_type.id,
    'pirate_hat',
    'Pirathatt',
    NULL,
    TRUE,
    5
FROM avatar_asset_types asset_type
WHERE asset_type.type_name = 'object'
  AND NOT EXISTS (
      SELECT 1
      FROM avatar_assets
      WHERE asset_key = 'pirate_hat'
  );