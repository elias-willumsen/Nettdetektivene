package edu.ntnu.idi.idatt.idatt2106_2026_09.service.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.AvatarObjectOptionResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.AvatarResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.AvatarStopProgressResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.EquipAvatarObjectRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.UpdateAvatarRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatar;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelection;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.AvatarAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarAssetSelectionRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarUnlockedAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Avatar backend for reading and equipping unlockable avatar objects.
 */
@Service
@RequiredArgsConstructor
public class AvatarService {

    private static final String OBJECT_TYPE = "object";
    private static final String DEFAULT_OBJECT_KEY = "detective_hat";
    private static final String DEFAULT_GENDER = "Jente";
    private static final String DEFAULT_SKIN_COLOR = "#f6d347";
    private static final String DEFAULT_HAIR_COLOR = "#3d2900";
    private static final String DEFAULT_EYE_COLOR = "#29c4dc";
    private static final String DEFAULT_CLOTHING_COLOR = "#5d55d2";
    private static final int SCORE_PER_COMPLETED_LEVEL = 115;
    private static final List<StopDefinition> PLAYABLE_STOPS = List.of(
            new StopDefinition("Nyhetskvartalet", 3),
            new StopDefinition("Fotografen", 3),
            new StopDefinition("Postkontoret", 3),
            new StopDefinition("Datasenteret", 4)
    );
    private static final int TOTAL_PLAYABLE_LEVELS = PLAYABLE_STOPS.stream()
            .mapToInt(StopDefinition::totalLevels)
            .sum();
    private static final int REWARD_LEVEL_SPANS = 4;

    private static final int XP_PER_LEVEL =
            (TOTAL_PLAYABLE_LEVELS * SCORE_PER_COMPLETED_LEVEL) / REWARD_LEVEL_SPANS;
    private static final List<RewardRule> REWARD_RULES = List.of(
            new RewardRule("detective_hat", 1),
            new RewardRule("hatt", 2),
            new RewardRule("glasses", 3),
            new RewardRule("medal", 4),
            new RewardRule("pirate_hat", 5)
    );

    private final UserAvatarRepository userAvatarRepository;
    private final AvatarAssetRepository avatarAssetRepository;
    private final UserAvatarUnlockedAssetRepository userAvatarUnlockedAssetRepository;
    private final UserAvatarAssetSelectionRepository userAvatarAssetSelectionRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Returns the current avatar state for the authenticated user.
     *
     * @param user authenticated user
     * @return avatar state with object options
     */
    @Transactional
    public AvatarResponse getMyAvatar(User user) {
        UserAvatar avatar = getRequiredAvatar(user);
        return toResponse(user, avatar);
    }

    /**
     * Saves the current avatar state for the authenticated user.
     *
     * @param user authenticated user
     * @param request avatar state to save
     * @return updated avatar state
     */
    @Transactional
    public AvatarResponse updateMyAvatar(User user, UpdateAvatarRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Avatardata mangler");
        }

        UserAvatar avatar = getRequiredAvatar(user);
        ProfileProgress profileProgress = syncProfileProgress(user);

        avatar.setGender(normalizeGender(request.gender()));
        avatar.setSkinColor(normalizeColor(request.skinColor(), "skinColor"));
        avatar.setHairColor(normalizeColor(request.hairColor(), "hairColor"));
        avatar.setEyeColor(normalizeColor(request.eyeColor(), "eyeColor"));
        avatar.setClothingColor(normalizeColor(request.clothingColor(), "clothingColor"));
        avatar.setDisplayName(normalizeDisplayName(request.displayName()));
        saveEquippedObject(user, avatar, normalizeOptionalObjectKey(request.equippedObjectKey()), profileProgress);

        userAvatarRepository.save(avatar);
        return toResponse(user, avatar);
    }

    /**
     * Equips an unlocked avatar object for the authenticated user.
     *
     * @param user authenticated user
     * @param request object key to equip
     * @return updated avatar state
     */
    @Transactional
    public AvatarResponse equipObject(User user, EquipAvatarObjectRequest request) {
        String objectKey = normalizeObjectKey(request);
        UserAvatar avatar = getRequiredAvatar(user);
        saveEquippedObject(user, avatar, objectKey, syncProfileProgress(user));
        return toResponse(user, avatar);
    }

    /**
     * Unequips the current object item for the authenticated user.
     *
     * @param user authenticated user
     * @return updated avatar state
     */
    @Transactional
    public AvatarResponse unequipObject(User user) {
        UserAvatar avatar = getRequiredAvatar(user);
        saveEquippedObject(user, avatar, null, syncProfileProgress(user));
        return toResponse(user, avatar);
    }

    /**
     * Sends the avatar response for the authenticated user.
     * @param user authenticated user
     * @param avatar avatar of the user
     * @return avatar response
     */
    private AvatarResponse toResponse(User user, UserAvatar avatar) {
        ProfileProgress profileProgress = syncProfileProgress(user);
        List<AvatarAsset> objectAssets = avatarAssetRepository
                .findAllByAssetType_TypeNameIgnoreCaseAndActiveTrueOrderBySortOrderAscAssetNameAsc(OBJECT_TYPE);

        Set<UUID> unlockedAssetIds = userAvatarUnlockedAssetRepository
                .findUnlockedAssetIdsByUsernameAndTypeName(user.getUsername(), OBJECT_TYPE);

        UserAvatarAssetSelection equippedSelection = userAvatarAssetSelectionRepository
                .findByAvatar_IdAndAssetType_TypeNameIgnoreCase(avatar.getId(), OBJECT_TYPE)
                .orElse(null);

        AvatarAsset equippedAsset = equippedSelection != null ? equippedSelection.getAsset() : null;
        UUID equippedAssetId = equippedAsset != null && isObjectUnlockedForUser(equippedAsset, unlockedAssetIds, profileProgress.score())
                ? equippedAsset.getId()
                : null;
        String equippedObjectKey = equippedAssetId != null ? equippedAsset.getAssetKey() : null;

        List<AvatarObjectOptionResponse> objectResponses = objectAssets.stream()
                .map(asset -> new AvatarObjectOptionResponse(
                        asset.getAssetKey(),
                        asset.getAssetName() != null && !asset.getAssetName().isBlank()
                                ? asset.getAssetName()
                                : asset.getAssetKey(),
                        isObjectUnlockedForUser(asset, unlockedAssetIds, profileProgress.score()),
                        asset.getId().equals(equippedAssetId)
                ))
                .toList();

        return new AvatarResponse(
                fallback(avatar.getGender(), DEFAULT_GENDER),
                fallback(avatar.getSkinColor(), DEFAULT_SKIN_COLOR),
                fallback(avatar.getHairColor(), DEFAULT_HAIR_COLOR),
                fallback(avatar.getEyeColor(), DEFAULT_EYE_COLOR),
                fallback(avatar.getClothingColor(), DEFAULT_CLOTHING_COLOR),
                fallback(avatar.getDisplayName(), user.getUsername()),
                equippedObjectKey,
                profileProgress.score(),
                profileProgress.currentLevel(),
                profileProgress.xpToNextLevel(),
                profileProgress.xpProgressPercent(),
                profileProgress.nextRewardKey(),
                profileProgress.nextRewardLevel(),
                profileProgress.stopProgress(),
                objectResponses
        );
    }

    /**
     * Fetches the avatar for the given user.
     * @param user the user to fetch the avatar for
     * @return the avatar for the user
     */
    private UserAvatar getRequiredAvatar(User user) {
        requirePersistedUser(user);

        return userAvatarRepository.findByUserUsername(user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Avatar mangler for brukeren i databasen"
                ));
    }

    /**
     * Saves the equipped object for the user.
     *
     * @param user the user to save the object for
     * @param avatar the avatar to save the object for
     * @param objectKey the key of the object to equip, or null to unequip
     * @param profileProgress current score and reward progression for the user
     */
    private void saveEquippedObject(User user, UserAvatar avatar, String objectKey, ProfileProgress profileProgress) {
        if (objectKey == null) {
            userAvatarAssetSelectionRepository.deleteByAvatar_IdAndAssetType_TypeNameIgnoreCase(
                    avatar.getId(),
                    OBJECT_TYPE
            );
            return;
        }

        AvatarAsset asset = avatarAssetRepository
                .findByAssetKeyIgnoreCaseAndAssetType_TypeNameIgnoreCaseAndActiveTrue(objectKey, OBJECT_TYPE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avatar objektet finnes ikke"));

        Set<UUID> unlockedAssetIds = userAvatarUnlockedAssetRepository
                .findUnlockedAssetIdsByUsernameAndTypeName(user.getUsername(), OBJECT_TYPE);

        if (!isObjectUnlockedForUser(asset, unlockedAssetIds, profileProgress.score())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Avatar objektet er ikke låst opp");
        }

        UserAvatarAssetSelection selection = userAvatarAssetSelectionRepository
                .findByAvatar_IdAndAssetType_TypeNameIgnoreCase(avatar.getId(), OBJECT_TYPE)
                .orElseGet(UserAvatarAssetSelection::new);

        selection.setAvatar(avatar);
        selection.setAssetType(asset.getAssetType());
        selection.setAsset(asset);
        userAvatarAssetSelectionRepository.save(selection);
    }

    /**
     * Normalise the object key.
     * @param request the request containing the object key
     * @return the normalized object key
     */
    private String normalizeObjectKey(EquipAvatarObjectRequest request) {
        if (request == null || request.objectKey() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "objectKey må være satt");
        }

        String normalizedObjectKey = request.objectKey().trim();
        if (normalizedObjectKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "objectKey må være satt");
        }

        return normalizedObjectKey;
    }

    /**
     * Normalise the optional object key.
     * @param objectKey the object key to normalize
     * @return the normalised object key, or null if the key is null or blank
     */
    private String normalizeOptionalObjectKey(String objectKey) {
        if (objectKey == null) {
            return null;
        }

        String normalizedObjectKey = objectKey.trim();
        return normalizedObjectKey.isBlank() ? null : normalizedObjectKey;
    }

    /**
     * Normalise gender.
     * @param gender gender to normalise
     * @return the normalised gender
     */
    private String normalizeGender(String gender) {
        String normalizedGender = normalizeRequiredField(gender, "gender");
        if (!normalizedGender.equals("Jente") && !normalizedGender.equals("Gutt")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "gender må være 'Jente' eller 'Gutt'");
        }
        return normalizedGender;
    }

    /**
     * Normalise colour.
     * @param color color to normalise
     * @param fieldName name of the field
     * @return the normalised color
     */
    private String normalizeColor(String color, String fieldName) {
        return normalizeRequiredField(color, fieldName);
    }

    /**
     * Normalise display name.
     * @param displayName display name to normalise
     * @return the normalised display name
     */
    private String normalizeDisplayName(String displayName) {
        String normalizedDisplayName = normalizeRequiredField(displayName, "displayName");
        if (normalizedDisplayName.length() > 31) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "displayName kan ikke være lengre enn 31 tegn");
        }
        return normalizedDisplayName;
    }

    /**
     * Normalise required field.
     * @param value value to normalise
     * @param fieldName name of the field
     * @return the normalised value
     */
    private String normalizeRequiredField(String value, String fieldName) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " må være satt");
        }

        String normalizedValue = value.trim();
        if (normalizedValue.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " må være satt");
        }

        return normalizedValue;
    }

    /**
     * Fallbacks to a default value if the value is null or blank.
     * @param value 16-digit hex color code
     * @param fallbackValue default value if the value is null or blank
     * @return the fallback value if the value is null or blank, otherwise the value itself
     */
    private String fallback(String value, String fallbackValue) {
        return value == null || value.isBlank() ? fallbackValue : value;
    }

    /**
     * Checks whether an avatar object is available to the user either by default,
     * by reward level, or through explicit unlock inventory rows.
     *
     * @param asset candidate asset
     * @param unlockedAssetIds explicit unlocked asset IDs for the user
     * @param score current score used for reward-based unlock checks
     * @return {@code true} when the object may be equipped by the user
     */
    private boolean isObjectUnlockedForUser(AvatarAsset asset, Set<UUID> unlockedAssetIds, int score) {
        if (DEFAULT_OBJECT_KEY.equalsIgnoreCase(asset.getAssetKey())) {
            return true;
        }

        Integer requiredLevel = requiredLevelForObject(asset.getAssetKey());
        if (requiredLevel != null) {
            return score >= requiredScoreForLevel(requiredLevel);
        }

        return unlockedAssetIds.contains(asset.getId());
    }

    /**
     * Resolves the reward level required for an object key, if the object is tied to progression.
     *
     * @param objectKey avatar object key
     * @return required level, or {@code null} when the object is not reward-gated
     */
    private Integer requiredLevelForObject(String objectKey) {
        return REWARD_RULES.stream()
                .filter(rule -> rule.key().equalsIgnoreCase(objectKey))
                .map(RewardRule::requiredLevel)
                .findFirst()
                .orElse(null);
    }

    /**
     * Loads derived profile progression from task progress and keeps the persisted user score aligned.
     *
     * @param user authenticated user
     * @return current derived profile progression
     */
    private ProfileProgress syncProfileProgress(User user) {
        ProfileProgress profileProgress = loadProfileProgress(user.getUsername());

        userRepository.findByUsername(user.getUsername()).ifPresent(persistedUser -> {
            if (persistedUser.getScore() != profileProgress.score()) {
                persistedUser.setScore(profileProgress.score());
                userRepository.save(persistedUser);
            }
        });

        return profileProgress;
    }

    /**
     * Derives stop progress, score, level and next reward from the user's persisted task progress.
     *
     * @param username username to load progression for
     * @return derived profile progression
     */
    private ProfileProgress loadProfileProgress(String username) {
        List<AvatarStopProgressResponse> stopProgress = jdbcTemplate.query("""
                SELECT
                    stop_point_progress.point_progress_name AS stop_title,
                    COUNT(task_progress.task_progress_id) AS total_levels,
                    COALESCE(SUM(CASE WHEN task_progress.completed THEN 1 ELSE 0 END), 0) AS completed_levels
                FROM game_session
                JOIN stop_point_progress
                    ON stop_point_progress.game_session_id = game_session.game_session_id
                LEFT JOIN task_progress
                    ON task_progress.stop_point_progress_id = stop_point_progress.stop_point_progress_id
                WHERE game_session.username = ?
                GROUP BY stop_point_progress.sequence_number, stop_point_progress.point_progress_name
                ORDER BY stop_point_progress.sequence_number
                """,
                ps -> ps.setString(1, username),
                (rs, rowNum) -> new AvatarStopProgressResponse(
                        rs.getString("stop_title"),
                        rs.getInt("completed_levels"),
                        rs.getInt("total_levels")
                )
        );

        if (stopProgress.isEmpty()) {
            stopProgress = PLAYABLE_STOPS.stream()
                    .map(stop -> new AvatarStopProgressResponse(stop.title(), 0, stop.totalLevels()))
                    .toList();
        }

        int completedLevelCount = stopProgress.stream()
                .mapToInt(AvatarStopProgressResponse::completedLevels)
                .sum();
        int score = completedLevelCount * SCORE_PER_COMPLETED_LEVEL;
        int currentLevel = Math.max(1, (score / XP_PER_LEVEL) + 1);
        int xpIntoCurrentLevel = score % XP_PER_LEVEL;
        int xpToNextLevel = XP_PER_LEVEL - xpIntoCurrentLevel;
        int xpProgressPercent = Math.min(100, (int) Math.round((xpIntoCurrentLevel * 100.0) / XP_PER_LEVEL));

        RewardRule nextReward = REWARD_RULES.stream()
                .filter(rule -> rule.requiredLevel() > 1)
                .filter(rule -> score < requiredScoreForLevel(rule.requiredLevel()))
                .findFirst()
                .orElse(null);

        return new ProfileProgress(
                stopProgress,
                score,
                currentLevel,
                score == 0 ? XP_PER_LEVEL : xpToNextLevel,
                xpProgressPercent,
                nextReward != null ? nextReward.key() : null,
                nextReward != null ? nextReward.requiredLevel() : null
        );
    }

    /**
     * Converts a reward level to the minimum score required to reach it.
     *
     * @param level reward level
     * @return required score threshold
     */
    private int requiredScoreForLevel(int level) {
        return Math.max(0, (level - 1) * XP_PER_LEVEL);
    }

    /**
     * Throws an exception if the user is null or has no username.
     * @param user the user to check
     */
    private void requirePersistedUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autentisert bruker mangler");
        }
    }

    /**
     * Progression rule for one unlockable reward object.
     *
     * @param key object key
     * @param requiredLevel level at which the object becomes available
     */
    private record RewardRule(String key, int requiredLevel) {}

    /**
     * Static metadata for one playable stop used as a fallback when no session exists yet.
     *
     * @param title stop title
     * @param totalLevels number of tasks in the stop
     */
    private record StopDefinition(String title, int totalLevels) {}

    /**
     * Derived profile progression returned from the current persisted game state.
     *
     * @param stopProgress progress per stop
     * @param score total score
     * @param currentLevel current level
     * @param xpToNextLevel remaining XP to the next level
     * @param xpProgressPercent current progress inside the level as a percentage
     * @param nextRewardKey next reward object key
     * @param nextRewardLevel level where the next reward unlocks
     */
    private record ProfileProgress(
            List<AvatarStopProgressResponse> stopProgress,
            int score,
            int currentLevel,
            int xpToNextLevel,
            int xpProgressPercent,
            String nextRewardKey,
            Integer nextRewardLevel
    ) {}
}