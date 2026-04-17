USE sandbox_db;

-- USERS
INSERT INTO users (username, password_hash, first_name, last_name, user_role, score, question_repeats)
VALUES
('feidafe', 'hash123', 'Feide André', 'Feidesen', 'USER', 120, 2),
('eliafe', 'hash456', 'Elias', 'Feide', 'USER', 200, 1),
('admin1', 'hash789', 'Admin', 'Bruker', 'ADMIN', 999, 0);

-- SCHOOLS
INSERT INTO schools (school_name)
VALUES
('Oslo Trondheimskole'),
('EnSkole Trondheim');

-- CLASSROOMS
INSERT INTO classrooms (classroom_name, total_score)
VALUES
('3A', 120),
('4C', 200),
('5B', 999);

-- USER <-> SCHOOL
INSERT INTO user_school_connector (user_fk, school_fk)
VALUES
('feidafe', 1),
('eliafe', 2),
('admin1', 2);

-- USER <-> CLASSROOM
INSERT INTO user_classroom_connector (user_fk, classroom_fk)
VALUES
('feidafe', 1),
('eliafe', 2),
('admin1', 3);

-- AVATARS
INSERT INTO avatars (user_fk)
VALUES
('feidafe'),
('eliafe'),
('admin1');

-- PATH STOPS
INSERT INTO path_stops (title, description_text)
VALUES
('Risikotrusler', 'Lær å kjenne igjen digitale risikotrusler og farlige situasjoner'),
('Falske nettsider', 'Lær å avsløre falske nettsider og mistenkelige innloggingssider'),
('Phishing e-post', 'Lær å oppdage phishing, farlige lenker og vedlegg');

-- LEVELS
INSERT INTO levels (stop_id, title, description_text)
VALUES
(1, 'Risikotrusler nivå 1', 'Kjenn igjen vanlige tegn på digitale risikotrusler'),
(1, 'Risikotrusler nivå 2', 'Vurder hvor alvorlig en trussel er i ulike situasjoner'),
(1, 'Risikotrusler nivå 3', 'Velg riktige tiltak når du oppdager en risiko'),
(2, 'Falske nettsider nivå 1', 'Sjekk adressefelt, domene og layout'),
(2, 'Falske nettsider nivå 2', 'Oppdag falske skjemaer og mistenkelige innloggingsfelt'),
(2, 'Falske nettsider nivå 3', 'Skill mellom trygge og manipulerte nettsider'),
(3, 'Phishing e-post nivå 1', 'Se etter faresignaler i avsender og emnefelt'),
(3, 'Phishing e-post nivå 2', 'Vurder lenker, vedlegg og hastepress i meldinger'),
(3, 'Phishing e-post nivå 3', 'Vet hva du skal rapportere og hvordan du skal reagere');

-- OFFICIAL NOTES
-- Ett notat per level
INSERT INTO official_notes (level_id, title, content)
VALUES
(1, 'Risikotrusler 1', 'Uventede meldinger, ukjente avsendere og unormale forespørsler er ofte faresignaler.'),
(2, 'Risikotrusler 2', 'En trussel bør vurderes ut fra konsekvens, sannsynlighet og hvem som blir påvirket.'),
(3, 'Risikotrusler 3', 'Stopp opp, ikke del informasjon, og varsle ansvarlig person ved mistanke om risiko.'),
(4, 'Falske nettsider 1', 'Falske nettsider kan ligne ekte sider, men avslører seg ofte i domene og detaljer.'),
(5, 'Falske nettsider 2', 'Mistenkelige skjemaer ber ofte om mer informasjon enn det som er nødvendig.'),
(6, 'Falske nettsider 3', 'Sammenlign innhold, lenker og sertifikat med det du forventer fra en ekte tjeneste.'),
(7, 'Phishing e-post 1', 'Feil språk, skarp tone og merkelige avsendere er vanlige tegn på phishing.'),
(8, 'Phishing e-post 2', 'Hold musepekeren over lenker og vær skeptisk til vedlegg du ikke forventer.'),
(9, 'Phishing e-post 3', 'Rapporter phishing i stedet for å svare, klikke eller videresende ukritisk.');

-- PRIVATE NOTES
INSERT INTO private_notes (user_fk, stop_id, title, content)
VALUES
('feidafe', 1, 'Risikotrusler', 'Må huske å stoppe opp når noe virker uvanlig eller haster for mye.'),
('feidafe', 2, 'Nettsider', 'Sjekk alltid domenet før jeg skriver inn passord.'),
('eliafe', 2, 'Falske sider', 'Logo og design kan se ekte ut selv om nettsiden er falsk.'),
('eliafe', 3, 'Phishing', 'Vedlegg fra ukjente avsendere skal ikke åpnes.');

-- COMPLETED LEVELS
INSERT INTO completed_levels (user_fk, level_id)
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
INSERT INTO completed_stops (user_fk, stop_id)
VALUES
('feidafe', 1),
('eliafe', 1);

-- UNLOCKED NOTES
INSERT INTO unlocked_notes (user_fk, note_id)
VALUES
('feidafe', 1),
('feidafe', 2),
('feidafe', 4),
('eliafe', 1),
('eliafe', 2),
('eliafe', 3),
('eliafe', 4),
('eliafe', 5);