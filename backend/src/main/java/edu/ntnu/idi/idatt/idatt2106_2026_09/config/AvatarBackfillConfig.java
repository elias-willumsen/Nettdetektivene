package edu.ntnu.idi.idatt.idatt2106_2026_09.config;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * Configuration for backfilling user avatars and starter avatar assets.
 */
@Configuration
public class AvatarBackfillConfig {

  private static final String DEFAULT_OBJECT_KEY = "detective_hat";

  /**
   * Registers an application runner that backfills missing avatar defaults at startup.
   *
   * @param avatarBackfillService service
   * @return runner
   */
  @Bean
  @ConditionalOnProperty(
          name = "app.seed-avatar-defaults",
          havingValue = "true"
  )
  ApplicationRunner backfillUserAvatarsRunner(AvatarBackfillService avatarBackfillService) {
    return args -> avatarBackfillService.backfill();
  }

  /**
   * Service for backfilling user avatars and starter avatar assets.
   */
  @Configuration
  static class AvatarBackfillService {

    private final JdbcTemplate jdbcTemplate;

    AvatarBackfillService(JdbcTemplate jdbcTemplate) {
      this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Backfills user avatars, starter unlocks and starter selections.
     */
    @Transactional
    public void backfill() {
      insertMissingUserAvatars();
      insertMissingUnlockedStarterAssets();
      insertMissingStarterSelections();
    }

    /**
     * Inserts missing user avatars.
     */
    private void insertMissingUserAvatars() {
      var usernames = jdbcTemplate.queryForList("""
                SELECT users.username
                FROM users
                LEFT JOIN user_avatars
                    ON user_avatars.username = users.username
                WHERE user_avatars.username IS NULL
                """, String.class);

      for (String username : usernames) {
        jdbcTemplate.update("""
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
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                uuidToBytes(UUID.randomUUID()),
                username,
                "Jente",
                "#eadb9c",
                "#000000",
                "#000000",
                "#343434",
                username
        );
      }
    }

    /**
     * Inserts missing unlocked starter assets.
     */
    private void insertMissingUnlockedStarterAssets() {
      var rows = jdbcTemplate.query("""
                SELECT users.username, avatar_assets.id AS asset_id
                FROM users
                JOIN avatar_assets
                    ON avatar_assets.asset_key = ?
                LEFT JOIN user_avatar_unlocked_assets unlocked
                    ON unlocked.username = users.username
                   AND unlocked.asset_id = avatar_assets.id
                WHERE unlocked.username IS NULL
                """,
              ps -> ps.setString(1, DEFAULT_OBJECT_KEY),
              (rs, rowNum) -> new UserAssetRow(
                      rs.getString("username"),
                      rs.getBytes("asset_id")
              )
      );

      for (UserAssetRow row : rows) {
        jdbcTemplate.update("""
                    INSERT INTO user_avatar_unlocked_assets (
                        username,
                        asset_id,
                        unlocked_at
                    )
                    VALUES (?, ?, ?)
                    """,
                row.username(),
                row.assetId(),
                Timestamp.from(Instant.now())
        );
      }
    }

    /**
     * Inserts missing starter equipment selections for users that already own the starter asset.
     */
    private void insertMissingStarterSelections() {
      var rows = jdbcTemplate.query("""
                SELECT user_avatars.id AS avatar_id,
                       avatar_assets.asset_type_id AS asset_type_id,
                       avatar_assets.id AS asset_id
                FROM user_avatars
                JOIN avatar_assets
                    ON avatar_assets.asset_key = ?
                LEFT JOIN user_avatar_asset_selection selection
                    ON selection.avatar_id = user_avatars.id
                   AND selection.asset_type_id = avatar_assets.asset_type_id
                WHERE selection.avatar_id IS NULL
                """,
              ps -> ps.setString(1, DEFAULT_OBJECT_KEY),
              (rs, rowNum) -> new AvatarSelectionRow(
                      rs.getBytes("avatar_id"),
                      rs.getBytes("asset_type_id"),
                      rs.getBytes("asset_id")
              )
      );

      for (AvatarSelectionRow row : rows) {
        jdbcTemplate.update("""
                    INSERT INTO user_avatar_asset_selection (
                        avatar_id,
                        asset_type_id,
                        asset_id,
                        selected_at
                    )
                    VALUES (?, ?, ?, ?)
                    """,
                row.avatarId(),
                row.assetTypeId(),
                row.assetId(),
                Timestamp.from(Instant.now())
        );
      }
    }

    /**
     * Converts UUID to bytes.
     * @param uuid uuid
     * @return bytes
     */
    private byte[] uuidToBytes(UUID uuid) {
      byte[] bytes = new byte[16];

      long mostSignificantBits = uuid.getMostSignificantBits();
      long leastSignificantBits = uuid.getLeastSignificantBits();

      for (int i = 0; i < 8; i++) {
        bytes[i] = (byte) (mostSignificantBits >>> (8 * (7 - i)));
        bytes[8 + i] = (byte) (leastSignificantBits >>> (8 * (7 - i)));
      }

      return bytes;
    }

    /**
     * Value object for user asset row.
     *
     * @param username username
     * @param assetId asset id
     */
    private record UserAssetRow(String username, byte[] assetId) {}

    /**
     * Value object for starter selection rows.
     *
     * @param avatarId avatar id
     * @param assetTypeId asset type id
     * @param assetId asset id
     */
    private record AvatarSelectionRow(byte[] avatarId, byte[] assetTypeId, byte[] assetId) {}
  }
}