package edu.ntnu.idi.idatt.idatt2106_2026_09.service.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.AvatarObjectOptionResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.AvatarResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.EquipAvatarObjectRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.UpdateAvatarRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatar;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelection;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarUnlockedAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.AvatarAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarAssetSelectionRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarUnlockedAssetRepository;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    private static final String STARTER_OBJECT_KEY = "hatt";
    private static final String DEFAULT_GENDER = "Jente";
    private static final String DEFAULT_SKIN_COLOR = "#f6d347";
    private static final String DEFAULT_HAIR_COLOR = "#3d2900";
    private static final String DEFAULT_EYE_COLOR = "#29c4dc";
    private static final String DEFAULT_CLOTHING_COLOR = "#5d55d2";

    private final UserAvatarRepository userAvatarRepository;
    private final AvatarAssetRepository avatarAssetRepository;
    private final UserAvatarUnlockedAssetRepository userAvatarUnlockedAssetRepository;
    private final UserAvatarAssetSelectionRepository userAvatarAssetSelectionRepository;

    /**
     * Returns the current avatar state for the authenticated user.
     *
     * @param user authenticated user
     * @return avatar state with object options
     */
    @Transactional
    public AvatarResponse getMyAvatar(User user) {
        UserAvatar avatar = ensureAvatar(user);
        ensureStarterObjectUnlocked(user);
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

        UserAvatar avatar = ensureAvatar(user);
        ensureStarterObjectUnlocked(user);

        avatar.setGender(normalizeGender(request.gender()));
        avatar.setSkinColor(normalizeColor(request.skinColor(), "skinColor"));
        avatar.setHairColor(normalizeColor(request.hairColor(), "hairColor"));
        avatar.setEyeColor(normalizeColor(request.eyeColor(), "eyeColor"));
        avatar.setClothingColor(normalizeColor(request.clothingColor(), "clothingColor"));
        avatar.setDisplayName(normalizeDisplayName(request.displayName()));
        saveEquippedObject(user, avatar, normalizeOptionalObjectKey(request.equippedObjectKey()));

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
        UserAvatar avatar = ensureAvatar(user);
        ensureStarterObjectUnlocked(user);
        saveEquippedObject(user, avatar, objectKey);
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
        UserAvatar avatar = ensureAvatar(user);
        ensureStarterObjectUnlocked(user);
        saveEquippedObject(user, avatar, null);
        return toResponse(user, avatar);
    }

    private AvatarResponse toResponse(User user, UserAvatar avatar) {
        List<AvatarAsset> objectAssets = avatarAssetRepository
                .findAllByAssetType_TypeNameIgnoreCaseAndActiveTrueOrderBySortOrderAscAssetNameAsc(OBJECT_TYPE);

        Set<UUID> unlockedAssetIds = userAvatarUnlockedAssetRepository
                .findUnlockedAssetIdsByUsernameAndTypeName(user.getUsername(), OBJECT_TYPE);

        UserAvatarAssetSelection equippedSelection = userAvatarAssetSelectionRepository
                .findByAvatar_IdAndAssetType_TypeNameIgnoreCase(avatar.getId(), OBJECT_TYPE)
                .orElse(null);

        UUID equippedAssetId = equippedSelection != null ? equippedSelection.getAsset().getId() : null;
        String equippedObjectKey = equippedSelection != null ? equippedSelection.getAsset().getAssetKey() : null;

        List<AvatarObjectOptionResponse> objectResponses = objectAssets.stream()
                .map(asset -> new AvatarObjectOptionResponse(
                        asset.getAssetKey(),
                        asset.getAssetName() != null && !asset.getAssetName().isBlank()
                                ? asset.getAssetName()
                                : asset.getAssetKey(),
                        unlockedAssetIds.contains(asset.getId()),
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
                objectResponses
        );
    }

    private UserAvatar ensureAvatar(User user) {
        requirePersistedUser(user);

        return userAvatarRepository.findByUserUsername(user.getUsername())
                .orElseGet(() -> {
                    UserAvatar avatar = new UserAvatar();
                    avatar.setUser(user);
                    avatar.setDisplayName(user.getUsername());
                    return userAvatarRepository.save(avatar);
                });
    }

    private void ensureStarterObjectUnlocked(User user) {
        AvatarAsset starterAsset = avatarAssetRepository
                .findByAssetKeyIgnoreCaseAndAssetType_TypeNameIgnoreCaseAndActiveTrue(
                        STARTER_OBJECT_KEY,
                        OBJECT_TYPE
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Starter-objektet for avatar mangler i databasen"
                ));

        if (userAvatarUnlockedAssetRepository.existsByUserUsernameAndAssetId(user.getUsername(), starterAsset.getId())) {
            return;
        }

        UserAvatarUnlockedAsset unlockedAsset = new UserAvatarUnlockedAsset();
        unlockedAsset.setUser(user);
        unlockedAsset.setAsset(starterAsset);
        userAvatarUnlockedAssetRepository.save(unlockedAsset);
    }

    private void saveEquippedObject(User user, UserAvatar avatar, String objectKey) {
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

        if (!userAvatarUnlockedAssetRepository.existsByUserUsernameAndAssetId(user.getUsername(), asset.getId())) {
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

    private String normalizeOptionalObjectKey(String objectKey) {
        if (objectKey == null) {
            return null;
        }

        String normalizedObjectKey = objectKey.trim();
        return normalizedObjectKey.isBlank() ? null : normalizedObjectKey;
    }

    private String normalizeGender(String gender) {
        String normalizedGender = normalizeRequiredField(gender, "gender");
        if (!normalizedGender.equals("Jente") && !normalizedGender.equals("Gutt")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "gender må være 'Jente' eller 'Gutt'");
        }
        return normalizedGender;
    }

    private String normalizeColor(String color, String fieldName) {
        return normalizeRequiredField(color, fieldName);
    }

    private String normalizeDisplayName(String displayName) {
        String normalizedDisplayName = normalizeRequiredField(displayName, "displayName");
        if (normalizedDisplayName.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "displayName kan ikke være lengre enn 31 tegn");
        }
        return normalizedDisplayName;
    }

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

    private String fallback(String value, String fallbackValue) {
        return value == null || value.isBlank() ? fallbackValue : value;
    }

    private void requirePersistedUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autentisert bruker mangler");
        }
    }
}