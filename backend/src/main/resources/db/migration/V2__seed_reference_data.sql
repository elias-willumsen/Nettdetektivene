-- LOCAL
-- USE sandbox_db

-- REMOTE
USE eliasaw_idatt2106_gruppe09_db;


-- SCHOOLS
INSERT INTO schools (school_id, school_name)
VALUES
    (X'00000000000000000000000000000001', 'Oslo Trondheimskole'),
    (X'00000000000000000000000000000002', 'EnSkole Trondheim');

-- USERS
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
)
VALUES
    ('feidafe', 'hash123', 'Feide André', 'Feidesen', 'PUPIL', X'00000000000000000000000000000001', 120, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
    ('eliafe', 'hash456', 'Elias', 'Feide', 'PUPIL', X'00000000000000000000000000000001', 200, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
    ('admin1', 'hash789', 'Admin', 'Bruker', 'TEACHER', X'00000000000000000000000000000002', 999, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

-- CLASSROOMS
INSERT INTO classrooms (classroom_id, title, description, created_at, updated_at)
VALUES
    (X'00000000000000000000000000000011', '3A', 'Klasse 3A', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (X'00000000000000000000000000000012', '4C', 'Klasse 4C', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (X'00000000000000000000000000000013', '5B', 'Klasse 5B', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- CLASSROOM TEACHERS
INSERT INTO classroom_teachers (classroom_id, username)
VALUES
    (X'00000000000000000000000000000011', 'admin1'),
    (X'00000000000000000000000000000012', 'admin1'),
    (X'00000000000000000000000000000013', 'admin1');

-- CLASSROOM STUDENTS
INSERT INTO classroom_students (classroom_id, username)
VALUES
    (X'00000000000000000000000000000011', 'feidafe'),
    (X'00000000000000000000000000000012', 'eliafe');

-- USER <-> SCHOOL
INSERT INTO user_school_connector (username, school_id)
VALUES
    ('feidafe', X'00000000000000000000000000000001'),
    ('eliafe', X'00000000000000000000000000000001'),
    ('admin1', X'00000000000000000000000000000002');

-- USER AVATARS
INSERT INTO user_avatars (id, username)
VALUES
    (X'00000000000000000000000000000021', 'feidafe'),
    (X'00000000000000000000000000000022', 'eliafe'),
    (X'00000000000000000000000000000023', 'admin1');

-- AVATAR ASSET TYPES
INSERT INTO avatar_asset_types (id, type_name)
VALUES
    (X'00000000000000000000000000000031', 'background'),
    (X'00000000000000000000000000000032', 'body'),
    (X'00000000000000000000000000000033', 'eyes');

-- AVATAR ASSETS
INSERT INTO avatar_assets (
    id,
    asset_type_id,
    asset_key,
    asset_name,
    asset_url,
    is_active,
    sort_order
)
VALUES
    (X'00000000000000000000000000000041', X'00000000000000000000000000000031', 'bg-blue', 'Blå bakgrunn', '/avatars/backgrounds/bg-blue.png', TRUE, 1),
    (X'00000000000000000000000000000042', X'00000000000000000000000000000031', 'bg-green', 'Grønn bakgrunn', '/avatars/backgrounds/bg-green.png', TRUE, 2),
    (X'00000000000000000000000000000043', X'00000000000000000000000000000032', 'body-fox', 'Revekropp', '/avatars/bodies/body-fox.png', TRUE, 1),
    (X'00000000000000000000000000000044', X'00000000000000000000000000000032', 'body-bear', 'Bjørnekropp', '/avatars/bodies/body-bear.png', TRUE, 2),
    (X'00000000000000000000000000000045', X'00000000000000000000000000000033', 'eyes-happy', 'Glade øyne', '/avatars/eyes/eyes-happy.png', TRUE, 1),
    (X'00000000000000000000000000000046', X'00000000000000000000000000000033', 'eyes-focused', 'Fokuserte øyne', '/avatars/eyes/eyes-focused.png', TRUE, 2);

-- USER AVATAR ASSET SELECTIONS
INSERT INTO user_avatar_asset_selection (avatar_id, asset_type_id, asset_id)
VALUES
    (X'00000000000000000000000000000021', X'00000000000000000000000000000031', X'00000000000000000000000000000041'),
    (X'00000000000000000000000000000021', X'00000000000000000000000000000032', X'00000000000000000000000000000043'),
    (X'00000000000000000000000000000021', X'00000000000000000000000000000033', X'00000000000000000000000000000045'),
    (X'00000000000000000000000000000022', X'00000000000000000000000000000031', X'00000000000000000000000000000042'),
    (X'00000000000000000000000000000022', X'00000000000000000000000000000032', X'00000000000000000000000000000044'),
    (X'00000000000000000000000000000022', X'00000000000000000000000000000033', X'00000000000000000000000000000046'),
    (X'00000000000000000000000000000023', X'00000000000000000000000000000031', X'00000000000000000000000000000041'),
    (X'00000000000000000000000000000023', X'00000000000000000000000000000032', X'00000000000000000000000000000044'),
    (X'00000000000000000000000000000023', X'00000000000000000000000000000033', X'00000000000000000000000000000045');

-- PATH STOPS
INSERT INTO path_stops (id, title, description_text, sort_order)
VALUES
    (X'00000000000000000000000000000051', 'Risikotrusler', 'Lær å kjenne igjen digitale risikotrusler og farlige situasjoner.', 1),
    (X'00000000000000000000000000000052', 'Falske nettsider', 'Lær å avsløre falske nettsider og mistenkelige innloggingssider.', 2),
    (X'00000000000000000000000000000053', 'Phishing-e-post', 'Lær å oppdage phishing, farlige lenker og vedlegg.', 3);

-- LEVELS
INSERT INTO levels (id, stop_id, title, description_text, sort_order)
VALUES
    (X'00000000000000000000000000000061', X'00000000000000000000000000000051', 'Risikotrusler nivå 1', 'Kjenn igjen vanlige tegn på digitale risikotrusler.', 1),
    (X'00000000000000000000000000000062', X'00000000000000000000000000000051', 'Risikotrusler nivå 2', 'Vurder hvor alvorlig en trussel er i ulike situasjoner.', 2),
    (X'00000000000000000000000000000063', X'00000000000000000000000000000051', 'Risikotrusler nivå 3', 'Velg riktige tiltak når du oppdager en risiko.', 3),
    (X'00000000000000000000000000000064', X'00000000000000000000000000000052', 'Falske nettsider nivå 1', 'Sjekk adressefelt, domene og layout.', 1),
    (X'00000000000000000000000000000065', X'00000000000000000000000000000052', 'Falske nettsider nivå 2', 'Oppdag falske skjemaer og mistenkelige innloggingsfelt.', 2),
    (X'00000000000000000000000000000066', X'00000000000000000000000000000052', 'Falske nettsider nivå 3', 'Skill mellom trygge og manipulerte nettsider.', 3),
    (X'00000000000000000000000000000067', X'00000000000000000000000000000053', 'Phishing-e-post nivå 1', 'Se etter faresignaler i avsender og emnefelt.', 1),
    (X'00000000000000000000000000000068', X'00000000000000000000000000000053', 'Phishing-e-post nivå 2', 'Vurder lenker, vedlegg og hastepress i meldinger.', 2),
    (X'00000000000000000000000000000069', X'00000000000000000000000000000053', 'Phishing-e-post nivå 3', 'Vit hva du skal rapportere og hvordan du skal reagere.', 3);

-- OFFICIAL NOTES
INSERT INTO official_notes (id, level_id, title, content, sort_order)
VALUES
    (X'00000000000000000000000000000071', X'00000000000000000000000000000061', 'Risikotrusler 1', 'Uventede meldinger, ukjente avsendere og unormale forespørsler er ofte faresignaler.', 1),
    (X'00000000000000000000000000000072', X'00000000000000000000000000000062', 'Risikotrusler 2', 'En trussel bør vurderes ut fra konsekvens, sannsynlighet og hvem som blir påvirket.', 1),
    (X'00000000000000000000000000000073', X'00000000000000000000000000000063', 'Risikotrusler 3', 'Stopp opp, ikke del informasjon, og varsle ansvarlig person ved mistanke om risiko.', 1),
    (X'00000000000000000000000000000074', X'00000000000000000000000000000064', 'Falske nettsider 1', 'Falske nettsider kan ligne ekte sider, men avslører seg ofte i domene og detaljer.', 1),
    (X'00000000000000000000000000000075', X'00000000000000000000000000000065', 'Falske nettsider 2', 'Mistenkelige skjemaer ber ofte om mer informasjon enn det som er nødvendig.', 1),
    (X'00000000000000000000000000000076', X'00000000000000000000000000000066', 'Falske nettsider 3', 'Sammenlign innhold, lenker og sertifikat med det du forventer fra en ekte tjeneste.', 1),
    (X'00000000000000000000000000000077', X'00000000000000000000000000000067', 'Phishing-e-post 1', 'Feil språk, skarp tone og merkelige avsendere er vanlige tegn på phishing.', 1),
    (X'00000000000000000000000000000078', X'00000000000000000000000000000068', 'Phishing-e-post 2', 'Hold musepekeren over lenker og vær skeptisk til vedlegg du ikke forventer.', 1),
    (X'00000000000000000000000000000079', X'00000000000000000000000000000069', 'Phishing-e-post 3', 'Rapporter phishing i stedet for å svare, klikke eller videresende ukritisk.', 1);

-- PRIVATE NOTES
INSERT INTO private_notes (id, username, stop_id, title, content)
VALUES
    (X'00000000000000000000000000000081', 'feidafe', X'00000000000000000000000000000051', 'Risikotrusler', 'Må huske å stoppe opp når noe virker uvanlig eller haster for mye.'),
    (X'00000000000000000000000000000082', 'feidafe', X'00000000000000000000000000000052', 'Nettsider', 'Sjekk alltid domenet før jeg skriver inn passord.'),
    (X'00000000000000000000000000000083', 'eliafe', X'00000000000000000000000000000052', 'Falske sider', 'Logo og design kan se ekte ut selv om nettsiden er falsk.'),
    (X'00000000000000000000000000000084', 'eliafe', X'00000000000000000000000000000053', 'Phishing', 'Vedlegg fra ukjente avsendere skal ikke åpnes.');

-- COMPLETED LEVELS
INSERT INTO completed_levels (username, level_id)
VALUES
    ('feidafe', X'00000000000000000000000000000061'),
    ('feidafe', X'00000000000000000000000000000062'),
    ('feidafe', X'00000000000000000000000000000064'),
    ('eliafe', X'00000000000000000000000000000061'),
    ('eliafe', X'00000000000000000000000000000062'),
    ('eliafe', X'00000000000000000000000000000063'),
    ('eliafe', X'00000000000000000000000000000064'),
    ('eliafe', X'00000000000000000000000000000065');

-- COMPLETED STOPS
INSERT INTO completed_stops (username, stop_id)
VALUES
    ('feidafe', X'00000000000000000000000000000051'),
    ('eliafe', X'00000000000000000000000000000051');

-- UNLOCKED NOTES
INSERT INTO unlocked_notes (username, note_id)
VALUES
    ('feidafe', X'00000000000000000000000000000071'),
    ('feidafe', X'00000000000000000000000000000072'),
    ('feidafe', X'00000000000000000000000000000074'),
    ('eliafe', X'00000000000000000000000000000071'),
    ('eliafe', X'00000000000000000000000000000072'),
    ('eliafe', X'00000000000000000000000000000073'),
    ('eliafe', X'00000000000000000000000000000074'),
    ('eliafe', X'00000000000000000000000000000075');

-- PROFANITY WORDS THAT ARE CENSORED
INSERT INTO censored_words
VALUES
    (X'00000000000000000000000000000091', 'fuck');
