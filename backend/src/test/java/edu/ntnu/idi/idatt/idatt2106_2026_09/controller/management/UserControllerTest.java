package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.CreateUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.UserResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.management.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserController}.
 * Verifies single-role user responses, school-scoped delegation,
 * and authenticated-user resolution behavior.
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthenticatedUserResolver authenticatedUserResolver;

    @InjectMocks
    private UserController userController;

    /**
     * Ensures the authenticated user endpoint returns the resolved user's details.
     */
    @Test
    void getMyUserShouldReturnAuthenticatedUserJson() {
        User user = authenticatedUser("TEACHER");
        user.setFirstName("Ada");
        user.setLastName("Lovelace");
        user.setUsername("adalovce");
        UsernamePasswordAuthenticationToken authentication = authToken(user, "ROLE_TEACHER");

        when(authenticatedUserResolver.resolve(authentication)).thenReturn(user);

        UserResponse response = userController.getMyUser(authentication).getBody();

        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo(user.getUsername());
        assertThat(response.firstName()).isEqualTo("Ada");
        assertThat(response.schoolId()).isEqualTo(user.getSchool().getSchoolId());
        assertThat(response.role()).isEqualTo(SystemRole.TEACHER);
    }

    /**
     * Ensures user listings are scoped to the authenticated user's school.
     */
    @Test
    void getUsersShouldReturnSchoolUsers() {
        User actingUser = authenticatedUser("TEACHER");
        User listedUser = authenticatedUser("PUPIL");
        listedUser.setFirstName("Grace");
        listedUser.setLastName("Hopper");
        listedUser.setUsername("grhopper");
        UsernamePasswordAuthenticationToken authentication = authToken(actingUser, "ROLE_TEACHER");

        when(authenticatedUserResolver.resolve(authentication)).thenReturn(actingUser);
        when(userService.findUsersInSchool(actingUser.getSchool(), actingUser))
                .thenReturn(List.of(listedUser));

        List<UserResponse> response = userController.getUsers(authentication).getBody();

        assertThat(response).isNotNull().hasSize(1);
        assertThat(response.getFirst().username()).isEqualTo("grhopper");
        assertThat(response.getFirst().role()).isEqualTo(SystemRole.PUPIL);
        verify(userService).findUsersInSchool(actingUser.getSchool(), actingUser);
    }

    /**
     * Ensures creating a user returns the created user payload with a created status.
     */
    @Test
    void createUserShouldReturnCreatedUserJson() {
        User actingUser = authenticatedUser("TEACHER");
        User createdUser = authenticatedUser("PUPIL");
        createdUser.setFirstName("Ada");
        createdUser.setLastName("Lovelace");
        createdUser.setUsername("adalovce");
        UsernamePasswordAuthenticationToken authentication = authToken(actingUser, "ROLE_TEACHER");
        CreateUserRequest request = new CreateUserRequest(
                "Ada",
                "Lovelace",
                "adalovce",
                "Password123",
                SystemRole.PUPIL
        );

        when(authenticatedUserResolver.resolve(authentication)).thenReturn(actingUser);
        when(userService.createUser(
                eq(actingUser.getSchool()),
                eq("Ada"),
                eq("Lovelace"),
                eq("adalovce"),
                eq("Password123"),
                eq(SystemRole.PUPIL)
        )).thenReturn(createdUser);

        var response = userController.createUser(authentication, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().username()).isEqualTo("adalovce");
        assertThat(response.getBody().role()).isEqualTo(SystemRole.PUPIL);
    }

    /**
     * Ensures invalid authentication principals surface as unauthorized resolution failures.
     */
    @Test
    void getMyUserShouldPropagateUnauthorizedForInvalidPrincipal() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "not-a-user",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );

        when(authenticatedUserResolver.resolve(authentication))
                .thenThrow(new AuthenticationCredentialsNotFoundException(
                        "authentication must contain an authenticated user"
                ));

        assertThatThrownBy(() -> userController.getMyUser(authentication))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class)
                .hasMessage("authentication must contain an authenticated user");
    }

    /**
     * Helper method to authenticate the user
     * @param roleName the role name
     * @return the authenticated user
     */
    private User authenticatedUser(String roleName) {
        School school = new School();
        ReflectionTestUtils.setField(school, "schoolId", UUID.randomUUID());

        User user = new User();
        ReflectionTestUtils.setField(user, "username", "okmartin");
        user.setSchool(school);
        user.setRole(SystemRole.valueOf(roleName));
        user.setActive(true);
        return user;
    }

    /**
     * Helper method to create authentication token for a user
     * @param user the acting user
     * @param authority the list of authority
     * @return the granted authority token
     */
    private UsernamePasswordAuthenticationToken authToken(User user, String authority) {
        return new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of(new SimpleGrantedAuthority(authority))
        );
    }
}
