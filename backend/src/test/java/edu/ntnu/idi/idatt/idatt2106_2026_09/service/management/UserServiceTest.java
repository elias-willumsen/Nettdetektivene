package edu.ntnu.idi.idatt.idatt2106_2026_09.service.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.UpdateUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthorizationService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserService}.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private AuthorizationService authorizationService;

    @InjectMocks
    private UserService userService;

    /**
     * Ensures that changing a persisted password should revoke the earlier refresh token
     */
    @Test
    void changePasswordShouldPersistEncodedPasswordAndRevokeRefreshTokens() {
        User user = persistedUser();

        when(passwordEncoder.encode("NewPassword123!")).thenReturn("encoded-password");

        userService.changePassword(user, "NewPassword123!");

        assertThat(user.getPasswordHash()).isEqualTo("encoded-password");
        verify(passwordEncoder).encode("NewPassword123!");
        verify(userRepository).save(user);
        verify(refreshTokenService).revokeAllRefreshTokens(user);
    }

    /**
     * Ensures that changing to a blank password is invalid
     */
    @Test
    void changePasswordShouldRejectBlankPassword() {
        User user = persistedUser();

        assertThatThrownBy(() -> userService.changePassword(user, " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rawPassword must not be blank");

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
        verify(refreshTokenService, never()).revokeAllRefreshTokens(any());
    }

    /**
     * Ensures that unpersisted users cannot change password
     */
    @Test
    void changePasswordShouldRejectUnpersistedUser() {
        User user = new User();

        assertThatThrownBy(() -> userService.changePassword(user, "NewPassword123!"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("user must be a persisted user");

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
        verify(refreshTokenService, never()).revokeAllRefreshTokens(any());
    }

    /**
     * Ensures that creating a new user with already existing username is rejected
     */
    @Test
    void createUserShouldReturnConflictWhenUsernameAlreadyExists() {
        School school = school();

        when(userRepository.existsBySchoolAndUsername(school, "adalovc"))
                .thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(
                school,
                "Ada",
                "Lovelace",
                "adalovc",
                "Password123!",
                SystemRole.PUPIL
        ))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(exception.getReason()).isEqualTo("Username already exists in school: adalovc");
                });
    }

    /**
     * Ensures that disabling a user is invalid if user does not exist within school
     */
    @Test
    void disableUserShouldReturnNotFoundWhenUserDoesNotExistInSchool() {
        School school = school();
        User actingAdmin = persistedUser();
        actingAdmin.setSchool(school);
        actingAdmin.setRole(SystemRole.TEACHER);

        when(userRepository.findByUsernameAndSchool(eq(actingAdmin.getUsername()), eq(school)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.disableUser(
                school,
                actingAdmin.getUsername(),
                actingAdmin
        ))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(exception.getReason()).isEqualTo("User not found in school");
                });
    }

    /**
     * Ensures that updating users should be conflicted if last teacher is school is demoted
     */
    @Test
    void updateUserShouldReturnConflictWhenDemotingLastActiveTeacher() {
        School school = school();
        User actingAdmin = persistedUser();
        actingAdmin.setSchool(school);
        actingAdmin.setRole(SystemRole.TEACHER);

        User targetUser = persistedUser();
        targetUser.setSchool(school);
        targetUser.setRole(SystemRole.TEACHER);
        targetUser.setActive(true);

        when(userRepository.findByUsernameAndSchool(targetUser.getUsername(), school))
                .thenReturn(Optional.of(targetUser));
        when(userRepository.countBySchoolAndActiveTrueAndRole(school, SystemRole.TEACHER))
                .thenReturn(1L);

        assertThatThrownBy(() -> userService.updateUser(
                school,
                targetUser.getUsername(),
                new UpdateUserRequest(null, null, null, SystemRole.PUPIL),
                actingAdmin
        ))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(exception.getReason()).isEqualTo("School must always have at least one active teacher");
                });
    }

    /**
     * Ensures that deleting user should conflict if said user has dependent records
     */
    @Test
    void deleteUserShouldReturnConflictWhenUserHasDependentRecords() {
        School school = school();
        User actingAdmin = persistedUser();
        actingAdmin.setSchool(school);
        actingAdmin.setRole(SystemRole.TEACHER);

        User targetUser = persistedUser();
        targetUser.setSchool(school);
        targetUser.setRole(SystemRole.PUPIL);
        targetUser.setActive(true);

        when(userRepository.findByUsernameAndSchool(targetUser.getUsername(), school))
                .thenReturn(Optional.of(targetUser));

        doThrow(new DataIntegrityViolationException("fk violation"))
                .when(userRepository)
                .flush();

        assertThatThrownBy(() -> userService.deleteUser(
                school,
                targetUser.getUsername(),
                actingAdmin
        ))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(exception.getReason()).isEqualTo(
                            "Cannot delete a user who is referenced by existing compliance records. Disable the account instead."
                    );
                });

        verify(refreshTokenService).deleteAllRefreshTokens(targetUser);
        verify(userRepository).delete(targetUser);
        verify(userRepository).flush();
    }

    /**
     * Helper method to create an instance of school
     * @return an instance of school
     */
    private School school() {
        School school = new School();
        ReflectionTestUtils.setField(school, "schoolId", UUID.randomUUID());
        return school;
    }

    /**
     * Helper method to create a persisted user
     * @return the persisted user
     */
    private User persistedUser() {
        School school = school();

        User user = new User();
        ReflectionTestUtils.setField(user, "username", "adalovc");
        user.setSchool(school);
        user.setPasswordHash("old-hash");
        user.setActive(true);
        user.setRole(SystemRole.PUPIL);
        return user;
    }
}
