-- Drop tables only if you are sure that you need to reset the tables.
DROP TABLE IF EXISTS unlocked_notes;
DROP TABLE IF EXISTS completed_levels;
DROP TABLE IF EXISTS completed_stops;
DROP TABLE IF EXISTS private_notes;
DROP TABLE IF EXISTS official_notes;
DROP TABLE IF EXISTS levels;
DROP TABLE IF EXISTS path_stops;
DROP TABLE IF EXISTS user_avatars;
DROP TABLE IF EXISTS user_classroom_connector;
DROP TABLE IF EXISTS user_school_connector;
DROP TABLE IF EXISTS classrooms;
DROP TABLE IF EXISTS schools;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS censored_words;
DROP TABLE IF EXISTS avatar_asset_types;
DROP TABLE IF EXISTS avatar_assets;
DROP TABLE IF EXISTS user_avatar_asset_selection;
DROP TABLE IF EXISTS auth_edit_events;
DROP TABLE IF EXISTS flyway_schema_history;
DROP TABLE IF EXISTS password_reset_tokens;
DROP TABLE IF EXISTS refresh_tokens;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS game_session;
DROP TABLE IF EXISTS stop_point_progress;

-- TODO: FOLLOW UP
DROP TABLE IF EXISTS task_progress;
