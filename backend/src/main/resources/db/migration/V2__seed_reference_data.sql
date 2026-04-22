-- LOCAL
-- USE sandbox_db

-- REMOTE
USE eliasaw_idatt2106_gruppe09_db;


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
    ('feidafe', 'hash123', 'Feide André', 'Feidesen', 'USER', 0x0123456789abcdef0123456789abcdef, 120, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
    ('eliafe', 'hash456', 'Elias', 'Feide', 'USER', 0x0123456789abcdef0123456789abcdef, 200, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
    ('admin1', 'hash789', 'Admin', 'Bruker', 'ADMIN', 0x1123456789abcdef0123456789abcdef, 999, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

-- SCHOOLS
INSERT INTO schools (school_id, school_name)
VALUES
    (0x0123456789abcdef0123456789abcdef, 'Oslo Trondheimskole'),
    (0x1123456789abcdef0123456789abcdef, 'EnSkole Trondheim');

-- CLASSROOMS
INSERT INTO classrooms (id, school_id, classroom_name, total_score)
VALUES
    (1, 0x0123456789abcdef0123456789abcdef, '3A', 120),
    (2, 0x1123456789abcdef0123456789abcdef, '4C', 200),
    (3, 0x1123456789abcdef0123456789abcdef, '5B', 999);

-- USER <-> SCHOOL
INSERT INTO user_school_connector (username, school_id)
VALUES
    ('feidafe', 0x0123456789abcdef0123456789abcdef),
    ('eliafe', 0x1123456789abcdef0123456789abcdef),
    ('admin1', 0x1123456789abcdef0123456789abcdef);

-- USER <-> CLASSROOM
INSERT INTO user_classroom_connector (username, classroom_id)
VALUES
    ('feidafe', 1),
    ('eliafe', 2),
    ('admin1', 3);

-- USER AVATARS
INSERT INTO user_avatars (id, username)
VALUES
    (1, 'feidafe'),
    (2, 'eliafe'),
    (3, 'admin1');

-- AVATAR ASSET TYPES
INSERT INTO avatar_asset_types (id, type_name)
VALUES
    (1, 'background'),
    (2, 'body'),
    (3, 'eyes');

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
    (1, 1, 'bg-blue', 'Blå bakgrunn', '/avatars/backgrounds/bg-blue.png', TRUE, 1),
    (2, 1, 'bg-green', 'Grønn bakgrunn', '/avatars/backgrounds/bg-green.png', TRUE, 2),
    (3, 2, 'body-fox', 'Revekropp', '/avatars/bodies/body-fox.png', TRUE, 1),
    (4, 2, 'body-bear', 'Bjørnekropp', '/avatars/bodies/body-bear.png', TRUE, 2),
    (5, 3, 'eyes-happy', 'Glade øyne', '/avatars/eyes/eyes-happy.png', TRUE, 1),
    (6, 3, 'eyes-focused', 'Fokuserte øyne', '/avatars/eyes/eyes-focused.png', TRUE, 2);

-- USER AVATAR ASSET SELECTIONS
INSERT INTO user_avatar_asset_selection (avatar_id, asset_type_id, asset_id)
VALUES
    (1, 1, 1),
    (1, 2, 3),
    (1, 3, 5),
    (2, 1, 2),
    (2, 2, 4),
    (2, 3, 6),
    (3, 1, 1),
    (3, 2, 4),
    (3, 3, 5);

-- PATH STOPS
INSERT INTO path_stops (id, title, description_text, sort_order)
VALUES
    (1, 'Risikotrusler', 'Lær å kjenne igjen digitale risikotrusler og farlige situasjoner.', 1),
    (2, 'Falske nettsider', 'Lær å avsløre falske nettsider og mistenkelige innloggingssider.', 2),
    (3, 'Phishing-e-post', 'Lær å oppdage phishing, farlige lenker og vedlegg.', 3);

-- LEVELS
INSERT INTO levels (id, stop_id, title, description_text, sort_order)
VALUES
    (1, 1, 'Risikotrusler nivå 1', 'Kjenn igjen vanlige tegn på digitale risikotrusler.', 1),
    (2, 1, 'Risikotrusler nivå 2', 'Vurder hvor alvorlig en trussel er i ulike situasjoner.', 2),
    (3, 1, 'Risikotrusler nivå 3', 'Velg riktige tiltak når du oppdager en risiko.', 3),
    (4, 2, 'Falske nettsider nivå 1', 'Sjekk adressefelt, domene og layout.', 1),
    (5, 2, 'Falske nettsider nivå 2', 'Oppdag falske skjemaer og mistenkelige innloggingsfelt.', 2),
    (6, 2, 'Falske nettsider nivå 3', 'Skill mellom trygge og manipulerte nettsider.', 3),
    (7, 3, 'Phishing-e-post nivå 1', 'Se etter faresignaler i avsender og emnefelt.', 1),
    (8, 3, 'Phishing-e-post nivå 2', 'Vurder lenker, vedlegg og hastepress i meldinger.', 2),
    (9, 3, 'Phishing-e-post nivå 3', 'Vit hva du skal rapportere og hvordan du skal reagere.', 3);

-- OFFICIAL NOTES
INSERT INTO official_notes (id, level_id, title, content, sort_order)
VALUES
    (1, 1, 'Risikotrusler 1', 'Uventede meldinger, ukjente avsendere og unormale forespørsler er ofte faresignaler.', 1),
    (2, 2, 'Risikotrusler 2', 'En trussel bør vurderes ut fra konsekvens, sannsynlighet og hvem som blir påvirket.', 1),
    (3, 3, 'Risikotrusler 3', 'Stopp opp, ikke del informasjon, og varsle ansvarlig person ved mistanke om risiko.', 1),
    (4, 4, 'Falske nettsider 1', 'Falske nettsider kan ligne ekte sider, men avslører seg ofte i domene og detaljer.', 1),
    (5, 5, 'Falske nettsider 2', 'Mistenkelige skjemaer ber ofte om mer informasjon enn det som er nødvendig.', 1),
    (6, 6, 'Falske nettsider 3', 'Sammenlign innhold, lenker og sertifikat med det du forventer fra en ekte tjeneste.', 1),
    (7, 7, 'Phishing-e-post 1', 'Feil språk, skarp tone og merkelige avsendere er vanlige tegn på phishing.', 1),
    (8, 8, 'Phishing-e-post 2', 'Hold musepekeren over lenker og vær skeptisk til vedlegg du ikke forventer.', 1),
    (9, 9, 'Phishing-e-post 3', 'Rapporter phishing i stedet for å svare, klikke eller videresende ukritisk.', 1);

-- PRIVATE NOTES
INSERT INTO private_notes (id, username, stop_id, title, content)
VALUES
    (1, 'feidafe', 1, 'Risikotrusler', 'Må huske å stoppe opp når noe virker uvanlig eller haster for mye.'),
    (2, 'feidafe', 2, 'Nettsider', 'Sjekk alltid domenet før jeg skriver inn passord.'),
    (3, 'eliafe', 2, 'Falske sider', 'Logo og design kan se ekte ut selv om nettsiden er falsk.'),
    (4, 'eliafe', 3, 'Phishing', 'Vedlegg fra ukjente avsendere skal ikke åpnes.');

-- COMPLETED LEVELS
INSERT INTO completed_levels (username, level_id)
VALUES
    ('feidafe', 1),
    ('feidafe', 2),
    ('feidafe', 4),
    ('eliafe', 1),
    ('eliafe', 2),
    ('eliafe', 3),
    ('eliafe', 4),
    ('eliafe', 5);

-- COMPLETED STOPS
INSERT INTO completed_stops (username, stop_id)
VALUES
    ('feidafe', 1),
    ('eliafe', 1);

-- UNLOCKED NOTES
INSERT INTO unlocked_notes (username, note_id)
VALUES
    ('feidafe', 1),
    ('feidafe', 2),
    ('feidafe', 4),
    ('eliafe', 1),
    ('eliafe', 2),
    ('eliafe', 3),
    ('eliafe', 4),
    ('eliafe', 5);

-- PROFANITY WORDS THAT ARE CENSORED
INSERT INTO censored_words
VALUES
    (1, 'fuck');
