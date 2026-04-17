USE sandbox_db;

-- USERS
INSERT INTO users (
    id,
    username,
    password_hash,
    first_name,
    last_name,
    user_role,
    score,
    question_repeats
)
VALUES
    (1, 'feidafe', 'hash123', 'Feide Andre', 'Feidesen', 'USER', 120, 2),
    (2, 'eliafe', 'hash456', 'Elias', 'Feide', 'USER', 200, 1),
    (3, 'admin1', 'hash789', 'Admin', 'Bruker', 'ADMIN', 999, 0);

-- SCHOOLS
INSERT INTO schools (id, school_name)
VALUES
    (1, 'Oslo Trondheimskole'),
    (2, 'EnSkole Trondheim');

-- CLASSROOMS
INSERT INTO classrooms (id, school_id, classroom_name, total_score)
VALUES
    (1, 1, '3A', 120),
    (2, 2, '4C', 200),
    (3, 2, '5B', 999);

-- USER <-> SCHOOL
INSERT INTO user_school_connector (user_id, school_id)
VALUES
    (1, 1),
    (2, 2),
    (3, 2);

-- USER <-> CLASSROOM
INSERT INTO user_classroom_connector (user_id, classroom_id)
VALUES
    (1, 1),
    (2, 2),
    (3, 3);

-- USER AVATARS
INSERT INTO user_avatars (id, user_id)
VALUES
    (1, 1),
    (2, 2),
    (3, 3);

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
    (1, 1, 'bg-blue', 'Blue Background', '/avatars/backgrounds/bg-blue.png', TRUE, 1),
    (2, 1, 'bg-green', 'Green Background', '/avatars/backgrounds/bg-green.png', TRUE, 2),
    (3, 2, 'body-fox', 'Fox Body', '/avatars/bodies/body-fox.png', TRUE, 1),
    (4, 2, 'body-bear', 'Bear Body', '/avatars/bodies/body-bear.png', TRUE, 2),
    (5, 3, 'eyes-happy', 'Happy Eyes', '/avatars/eyes/eyes-happy.png', TRUE, 1),
    (6, 3, 'eyes-focused', 'Focused Eyes', '/avatars/eyes/eyes-focused.png', TRUE, 2);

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
    (1, 'Risikotrusler', 'Laer a kjenne igjen digitale risikotrusler og farlige situasjoner.', 1),
    (2, 'Falske nettsider', 'Laer a avslore falske nettsider og mistenkelige innloggingssider.', 2),
    (3, 'Phishing e-post', 'Laer a oppdage phishing, farlige lenker og vedlegg.', 3);

-- LEVELS
INSERT INTO levels (id, stop_id, title, description_text, sort_order)
VALUES
    (1, 1, 'Risikotrusler niva 1', 'Kjenn igjen vanlige tegn pa digitale risikotrusler.', 1),
    (2, 1, 'Risikotrusler niva 2', 'Vurder hvor alvorlig en trussel er i ulike situasjoner.', 2),
    (3, 1, 'Risikotrusler niva 3', 'Velg riktige tiltak nar du oppdager en risiko.', 3),
    (4, 2, 'Falske nettsider niva 1', 'Sjekk adressefelt, domene og layout.', 1),
    (5, 2, 'Falske nettsider niva 2', 'Oppdag falske skjemaer og mistenkelige innloggingsfelt.', 2),
    (6, 2, 'Falske nettsider niva 3', 'Skill mellom trygge og manipulerte nettsider.', 3),
    (7, 3, 'Phishing e-post niva 1', 'Se etter faresignaler i avsender og emnefelt.', 1),
    (8, 3, 'Phishing e-post niva 2', 'Vurder lenker, vedlegg og hastepress i meldinger.', 2),
    (9, 3, 'Phishing e-post niva 3', 'Vet hva du skal rapportere og hvordan du skal reagere.', 3);

-- OFFICIAL NOTES
INSERT INTO official_notes (id, level_id, title, content, sort_order)
VALUES
    (1, 1, 'Risikotrusler 1', 'Uventede meldinger, ukjente avsendere og unormale foresporsler er ofte faresignaler.', 1),
    (2, 2, 'Risikotrusler 2', 'En trussel bor vurderes ut fra konsekvens, sannsynlighet og hvem som blir pavirket.', 1),
    (3, 3, 'Risikotrusler 3', 'Stopp opp, ikke del informasjon, og varsle ansvarlig person ved mistanke om risiko.', 1),
    (4, 4, 'Falske nettsider 1', 'Falske nettsider kan ligne ekte sider, men avslorer seg ofte i domene og detaljer.', 1),
    (5, 5, 'Falske nettsider 2', 'Mistenkelige skjemaer ber ofte om mer informasjon enn det som er nodvendig.', 1),
    (6, 6, 'Falske nettsider 3', 'Sammenlign innhold, lenker og sertifikat med det du forventer fra en ekte tjeneste.', 1),
    (7, 7, 'Phishing e-post 1', 'Feil sprak, skarp tone og merkelige avsendere er vanlige tegn pa phishing.', 1),
    (8, 8, 'Phishing e-post 2', 'Hold musepekeren over lenker og vaer skeptisk til vedlegg du ikke forventer.', 1),
    (9, 9, 'Phishing e-post 3', 'Rapporter phishing i stedet for a svare, klikke eller videresende ukritisk.', 1);

-- PRIVATE NOTES
INSERT INTO private_notes (id, user_id, stop_id, title, content)
VALUES
    (1, 1, 1, 'Risikotrusler', 'Ma huske a stoppe opp nar noe virker uvanlig eller haster for mye.'),
    (2, 1, 2, 'Nettsider', 'Sjekk alltid domenet for jeg skriver inn passord.'),
    (3, 2, 2, 'Falske sider', 'Logo og design kan se ekte ut selv om nettsiden er falsk.'),
    (4, 2, 3, 'Phishing', 'Vedlegg fra ukjente avsendere skal ikke apnes.');

-- COMPLETED LEVELS
INSERT INTO completed_levels (user_id, level_id)
VALUES
    (1, 1),
    (1, 2),
    (1, 4),
    (2, 1),
    (2, 2),
    (2, 3),
    (2, 4),
    (2, 5);

-- COMPLETED STOPS
INSERT INTO completed_stops (user_id, stop_id)
VALUES
    (1, 1),
    (2, 1);

-- UNLOCKED NOTES
INSERT INTO unlocked_notes (user_id, note_id)
VALUES
    (1, 1),
    (1, 2),
    (1, 4),
    (2, 1),
    (2, 2),
    (2, 3),
    (2, 4),
    (2, 5);
