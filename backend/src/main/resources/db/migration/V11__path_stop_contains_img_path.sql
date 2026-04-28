START TRANSACTION;

ALTER TABLE path_stops
    ADD COLUMN asset_url VARCHAR(100) NOT NULL
        DEFAULT 'src/assets/images/default.png';

UPDATE path_stops
    SET
        title = CASE id
            WHEN X'00000000000000000000000000000051' THEN 'Nyhetskvartalet'
            WHEN X'00000000000000000000000000000052' THEN 'Fotografen'
            WHEN X'00000000000000000000000000000053' THEN 'Postkontoret'
        END,
        description_text = CASE id
            WHEN X'00000000000000000000000000000051' THEN 'Lær å vurdere nyheter, kilder og digitale trusler i en travel nyhetsredaksjon.'
            WHEN X'00000000000000000000000000000052' THEN 'Lær å avsløre falske AI-genererte og manipulerte bilder.'
            WHEN X'00000000000000000000000000000053' THEN 'Lær å oppdage phishing, farlige lenker og vedlegg.'
        END,
        sort_order = CASE id
            WHEN X'00000000000000000000000000000051' THEN 1
            WHEN X'00000000000000000000000000000052' THEN 2
            WHEN X'00000000000000000000000000000053' THEN 3
        END,
        asset_url = CASE id
            WHEN X'00000000000000000000000000000051' THEN '/images/stops/newsquarter.png'
            WHEN X'00000000000000000000000000000052' THEN '/images/stops/photobooth.png'
            WHEN X'00000000000000000000000000000053' THEN '/images/stops/postoffice.png'
        END,
    updated_at = NOW()
    WHERE id IN (
    X'00000000000000000000000000000051',
    X'00000000000000000000000000000052',
    X'00000000000000000000000000000053'
);

COMMIT;