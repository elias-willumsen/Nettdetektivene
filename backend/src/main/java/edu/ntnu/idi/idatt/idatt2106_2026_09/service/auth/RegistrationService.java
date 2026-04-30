package edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.auth.AuthenticationRequestException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.AvatarAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatar;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarAssetSelection;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.avatar.UserAvatarUnlockedAsset;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.AvatarAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarAssetSelectionRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.avatar.UserAvatarUnlockedAssetRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.SchoolRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles account registration against JPA entities.
 */
@Service
@RequiredArgsConstructor
public class RegistrationService {

    static final String SUCCESS_MESSAGE =
            "Kontoen er registrert. Du kan nå logge inn med Feide mock innloggingsskjema.";
    private static final String STARTER_OBJECT_KEY = "detective_hat";
    private static final String OBJECT_TYPE = "object";

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final UserAvatarRepository userAvatarRepository;
    private final AvatarAssetRepository avatarAssetRepository;
    private final UserAvatarUnlockedAssetRepository userAvatarUnlockedAssetRepository;
    private final UserAvatarAssetSelectionRepository userAvatarAssetSelectionRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registers a new user, creates missing schools if necessary, and links the user to all provided schools.
     *
     * @param request registration payload
     * @return success response message
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (request == null) {
            throw new AuthenticationRequestException("request must not be null");
        }

        String username = normalizeRequired(request.username(), "username", ValidationConstants.USERNAME_MAX);
        String password = requirePassword(request.password());
        String firstName = normalizeRequired(request.firstName(), "firstName", ValidationConstants.GEN_NAME_MAX);
        String lastName = normalizeRequired(request.lastName(), "lastName", ValidationConstants.GEN_NAME_MAX);
        Set<String> schoolNames = parseSchools(request.schools());
        SystemRole role = request.role();

        if (role == null) {
            throw new AuthenticationRequestException("role must not be null");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brukernavnet er allerede i bruk");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        Set<School> resolvedSchools = resolveSchools(schoolNames);
        user.setSchool(resolvedSchools.iterator().next());
        user.setSchools(resolvedSchools);

        User savedUser = userRepository.save(user);
        createDefaultAvatar(savedUser);

        return new RegisterResponse(SUCCESS_MESSAGE);
    }

    private void createDefaultAvatar(User user) {
        UserAvatar avatar = new UserAvatar();
        avatar.setUser(user);
        avatar.setDisplayName(user.getUsername());
        userAvatarRepository.save(avatar);

        AvatarAsset starterAsset = avatarAssetRepository
                .findByAssetKeyIgnoreCaseAndAssetType_TypeNameIgnoreCaseAndActiveTrue(
                        STARTER_OBJECT_KEY,
                        OBJECT_TYPE
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Starter-objektet for avatar er ikke seedet i databasen"
                ));

        UserAvatarUnlockedAsset unlockedAsset = new UserAvatarUnlockedAsset();
        unlockedAsset.setUser(user);
        unlockedAsset.setAsset(starterAsset);
        userAvatarUnlockedAssetRepository.save(unlockedAsset);

        UserAvatarAssetSelection selection = new UserAvatarAssetSelection();
        selection.setAvatar(avatar);
        selection.setAssetType(starterAsset.getAssetType());
        selection.setAsset(starterAsset);
        userAvatarAssetSelectionRepository.save(selection);
    }

    /**
     * Helper method to resolve and fetch a user's list of schools
     * @param schoolNames names of the schools
     * @return requested list
     */
    private Set<School> resolveSchools(Set<String> schoolNames) {
        Set<School> schools = new LinkedHashSet<>();

        for (String schoolName : schoolNames) {
            School school = schoolRepository.findBySchoolName(schoolName)
                    .orElseGet(() -> {
                        School newSchool = new School();
                        newSchool.setSchoolName(schoolName);
                        return schoolRepository.save(newSchool);
                    });
            schools.add(school);
        }

        return schools;
    }

    /**
     * Helper method to validate password requirement
     * @param value the value of the password
     * @return exception messages if fails else value
     */
    private String requirePassword(String value) {
        if (value == null || value.isBlank()) {
            throw new AuthenticationRequestException("password must not be blank");
        }

        if (value.length() > 255) {
            throw new AuthenticationRequestException("password is too long");
        }

        return value;
    }

    /**
     * Helper method to parse the list of schools
     * @param schoolsValue the value of the schools
     * @return the parsed string
     */
    private Set<String> parseSchools(String schoolsValue) {
        if (schoolsValue == null) {
            throw new AuthenticationRequestException("schools must not be blank");
        }

        Set<String> schoolNames = Arrays.stream(schoolsValue.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(value -> normalizeRequired(value, "school", 100))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (schoolNames.isEmpty()) {
            throw new AuthenticationRequestException("schools must not be blank");
        }

        return schoolNames;
    }

    /**
     * Helper method to normalise required fields
     * @param value the string value
     * @param fieldName the string field name
     * @param maxLength maxlength of the value
     * @return normalised value
     */
    private String normalizeRequired(String value, String fieldName, int maxLength) {
        if (value == null) {
            throw new AuthenticationRequestException(fieldName + " must not be blank");
        }

        String normalizedValue = value.trim();
        if (normalizedValue.isBlank()) {
            throw new AuthenticationRequestException(fieldName + " must not be blank");
        }

        if (normalizedValue.length() > maxLength) {
            throw new AuthenticationRequestException(fieldName + " is too long");
        }

        return normalizedValue;
    }
}
