package edu.ntnu.idi.idatt.idatt2106_2026_09.service.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.UpdateUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthorizationService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.RefreshTokenService;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Service responsible for school-scoped user administration workflows.
 * Handles user creation, account state changes, role updates,
 * and school-level authorization enforcement.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final AuthorizationService authorizationService;

    /**
     * Creates a new active user within the given school.
     *
     * @param school owning school
     * @param firstName user first name
     * @param lastName user last name
     * @param username username
     * @param rawPassword raw password before hashing
     * @param role role to assign within the school
     * @return the created user
     * @throws IllegalArgumentException if input is invalid, the email already exists, or the role is invalid
     */
    @Transactional
    public User createUser(
            School school,
            String firstName,
            String lastName,
            String username,
            String rawPassword,
            SystemRole role
    ) {
        validateSchool(school);
        validateRequiredInput("firstName", firstName);
        validateRequiredInput("lastName", lastName);
        validateRequiredInput("username", username);
        validateRequiredInput("rawPassword", rawPassword);
        validateRole(role);

        String normalizedFirstName = firstName.trim();
        String normalizedLastName = lastName.trim();

        if (userRepository.existsBySchoolAndUsername(school, username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists in school: " + username
            );
        }

        User user = new User();
        user.setSchool(school);
        user.setFirstName(normalizedFirstName);
        user.setLastName(normalizedLastName);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setActive(true);
        user.setRole(role);
        return userRepository.save(user);
    }

    /**
     * Changes the password for an existing user and revokes all active refresh tokens.
     *
     * @param user user whose password should be changed
     * @param rawPassword raw replacement password
     * @throws IllegalArgumentException if the user is not persisted or the password is blank
     */
    @Transactional
    public void changePassword(
            User user,
            String rawPassword
    ) {
        validatePersistedUser(user);
        validateRequiredInput("rawPassword", rawPassword);

        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        userRepository.save(user);
        refreshTokenService.revokeAllRefreshTokens(user);
    }

    /**
     * Disables a user account within the given school.
     *
     * @param school owning school
     * @param username identifier of the user to disable
     * @param actingUser admin performing the operation
     * @throws IllegalArgumentException if the target user is not found
     * @throws IllegalStateException if disabling the user would remove the last active admin
     */
    @Transactional
    public void disableUser(
            School school,
            String username,
            User actingUser
    ) {
        authorizationService.ensureTeacher(actingUser, school);
        User targetUser = loadUserInSchool(username, school);
        ensureNotLastActiveTeacher(targetUser, school);
        targetUser.setActive(false);
        userRepository.save(targetUser);
        refreshTokenService.revokeAllRefreshTokens(targetUser);
    }

    /**
     * Enables a user account within the given school.
     *
     * @param school owning school
     * @param username identifier of the user to enable
     * @param actingUser admin performing the operation
     * @throws IllegalArgumentException if the target user is not found
     */
    @Transactional
    public void enableUser(
            School school,
            String username,
            User actingUser
    ) {
        authorizationService.ensureTeacher(actingUser, school);
        User targetUser = loadUserInSchool(username, school);
        targetUser.setActive(true);
        userRepository.save(targetUser);
    }

    /**
     * Updates a user's profile information within the given school.
     * Only provided (non-null) fields will be updated.
     *
     * @param school owning school
     * @param username identifier of the user to update
     * @param request update request with optional fields
     * @param actingUser admin performing the operation
     * @throws IllegalArgumentException if the target user is not found or email already exists
     */
    @Transactional
    public void updateUser(
            School school,
            String username,
            UpdateUserRequest request,
            User actingUser
    ) {
        authorizationService.ensureTeacher(actingUser, school);
        User targetUser = loadUserInSchool(username, school);

        // Update firstName if provided
        if (request.firstName() != null && !request.firstName().isBlank()) {
            targetUser.setFirstName(request.firstName().trim());
        }

        // Update lastName if provided
        if (request.lastName() != null && !request.lastName().isBlank()) {
            targetUser.setLastName(request.lastName().trim());
        }

        // Update username if provided (must be unique in school)
        if (request.username() != null && !request.username().isBlank()) {
            if (!request.username().equals(targetUser.getUsername())) {
                if (userRepository.existsBySchoolAndUsername(school, username)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "User already exists in school: " + username
                    );
                }
                targetUser.setUsername(request.username());
            }
        }

        // Update role if provided
        if (request.role() != null) {
            validateRole(request.role());
            if (targetUser.getRole() != request.role()) {
                if (targetUser.getRole() == SystemRole.TEACHER) {
                    ensureNotLastActiveTeacher(targetUser, school);
                }
                targetUser.setRole(request.role());
            }
        }

        userRepository.save(targetUser);
    }

    /**
     * Updates a role for a user within the given school.
     *
     * @param school owning school
     * @param username identifier of the user receiving the role
     * @param role role to assign
     * @param actingUser teacher performing the operation
     * @throws IllegalArgumentException if the target user or role is invalid
     */
    @Transactional
    public void updateRole(
            School school,
            String username,
            SystemRole role,
            User actingUser
    ) {
        authorizationService.ensureTeacher(actingUser, school);
        validateRole(role);

        User targetUser = loadUserInSchool(username, school);
        if (targetUser.getRole() == role) {
            return;
        }

        if (targetUser.getRole() == SystemRole.TEACHER) {
            ensureNotLastActiveTeacher(targetUser, school);
        }

        targetUser.setRole(role);
        userRepository.save(targetUser);
    }

    /**
     * Returns all users in the given school for an authenticated admin or manager.
     *
     * @param school school whose users should be returned
     * @param actingUser admin or manager performing the lookup
     * @return users belonging to the school
     */
    @Transactional(readOnly = true)
    public List<User> findUsersInSchool(
            School school,
            User actingUser
    ) {
        authorizationService.ensureTeacher(actingUser, school);
        return userRepository.findAllBySchool(school);
    }

    /**
     * Validates that a required string argument contains non-blank text.
     *
     * @param fieldName name of the field being validated
     * @param value value to validate
     * @throws IllegalArgumentException if the value is null, empty, or blank
     */
    private void validateRequiredInput(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    /**
     * Validates that a target user exists as a persisted record.
     *
     * @param user user to validate
     * @throws IllegalArgumentException if the user is null or not persisted
     */
    private void validatePersistedUser(User user) {
        if (user == null || user.getUsername() == null) {
            throw new IllegalArgumentException("user must be a persisted user");
        }
    }

    /**
     * Ensures that the target user is not the last active teacher in the school.
     *
     * @param targetUser user being modified
     * @param school school scope
     * @throws IllegalStateException if the operation would remove the last active admin
     */
    private void ensureNotLastActiveTeacher(User targetUser, School school) {
        if (!targetUser.isActive() || targetUser.getRole() != SystemRole.TEACHER) {
            return;
        }

        long activeAdminCount = userRepository.countBySchoolAndActiveTrueAndRole(
                school,
                SystemRole.TEACHER
        );

        if (activeAdminCount <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "School must always have at least one active teacher"
            );
        }
    }

    /**
     * Normalizes an email address for uniqueness checks and persistence.
     *
     * @param email email value to normalize
     * @return normalized email value
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Loads a user inside a school or fails.
     *
     * @param username user identifier
     * @param school school scope
     * @return matching user in the school
     * @throws IllegalArgumentException if the user is not found
     */
    private User loadUserInSchool(String username, School school) {
        validateSchool(school);

        if (username == null) {
            throw new IllegalArgumentException("targetUserId must not be null");
        }

        return userRepository.findByUsernameAndSchool(username, school)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found in school"
                ));
    }

    /**
     * Helper method to validate a user's role
     * @param role the user's role
     */
    private void validateRole(SystemRole role) {
        if (role == null) {
            throw new IllegalArgumentException("role must not be null");
        }
    }

    /**
     * Deletes a user permanently from the given school.
     *
     * @param school owning school
     * @param username identifier of the user to delete
     * @param actingUser admin performing the operation
     * @throws IllegalArgumentException if the target user is not found
     * @throws IllegalStateException if deleting the user would remove the last active admin
     */
    @Transactional
    public void deleteUser(
            School school,
            String username,
            User actingUser
    ) {
        authorizationService.ensureTeacher(actingUser, school);
        User targetUser = loadUserInSchool(username, school);
        ensureNotLastActiveTeacher(targetUser, school);
        refreshTokenService.deleteAllRefreshTokens(targetUser);
        try {
            userRepository.delete(targetUser);
            userRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a user who is referenced by existing compliance records. Disable the account instead."
            );
        }
    }

    /**
     * Validates that a school reference is present.
     *
     * @param school school to validate
     * @throws IllegalArgumentException if the school is invalid
     */
    private void validateSchool(School school) {
        if (school == null || school.getSchoolId() == null) {
            throw new IllegalArgumentException("school must not be null");
        }
    }

}
