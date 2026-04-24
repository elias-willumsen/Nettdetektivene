START TRANSACTION;

ALTER TABLE path_stops
    ADD COLUMN asset_url VARCHAR(100) NOT NULL
        DEFAULT 'src/assets/images/default.png';

COMMIT;