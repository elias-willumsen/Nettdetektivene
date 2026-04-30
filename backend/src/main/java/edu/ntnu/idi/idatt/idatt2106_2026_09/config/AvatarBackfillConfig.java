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
 * Configuration for backfilling user avatars and hat assets.
 */
@Configuration
public class AvatarBackfillConfig {

  /**
   * Backfills user avatars and hat assets.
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
   * Service for backfilling user avatars and hat assets.
   */
  @Configuration
  static class AvatarBackfillService {

    private final JdbcTemplate jdbcTemplate;

    AvatarBackfillService(JdbcTemplate jdbcTemplate) {
      this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Backfills user avatars and hat assets.
     */
    @Transactional
    public void backfill() {
      insertMissingUserAvatars();
      insertMissingUnlockedHatAssets();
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
                "#f6d347",
                "#3d2900",
                "#29c4dc",
                "#5d55d2",
                username
        );
      }
    }

    /**
     * Inserts missing unlocked hat assets.
     */
    private void insertMissingUnlockedHatAssets() {
      var rows = jdbcTemplate.query("""
                SELECT users.username, avatar_assets.id AS asset_id
                FROM users
                JOIN avatar_assets
                    ON avatar_assets.asset_key = 'hatt'
                LEFT JOIN user_avatar_unlocked_assets unlocked
                    ON unlocked.username = users.username
                   AND unlocked.asset_id = avatar_assets.id
                WHERE unlocked.username IS NULL
                """,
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
     * @param username username
     * @param assetId asset id
     */
    private record UserAssetRow(String username, byte[] assetId) {}
  }
}