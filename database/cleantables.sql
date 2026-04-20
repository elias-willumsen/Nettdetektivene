SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE unlocked_notes;
TRUNCATE TABLE completed_levels;
TRUNCATE TABLE completed_stops;
TRUNCATE TABLE private_notes;
TRUNCATE TABLE official_notes;
TRUNCATE TABLE levels;
TRUNCATE TABLE path_stops;
TRUNCATE TABLE avatars;
TRUNCATE TABLE user_classroom_connector;
TRUNCATE TABLE user_school_connector;
TRUNCATE TABLE classrooms;
TRUNCATE TABLE schools;
TRUNCATE TABLE users;
TRUNCATE TABLE censored_words;

SET FOREIGN_KEY_CHECKS = 1;