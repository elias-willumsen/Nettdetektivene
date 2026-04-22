package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.CreateUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.UpdateUserRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.UserResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.RequireTeacher;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.management.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing school-scoped user management endpoints.
 */
@Tag(name = "User Management", description = "Endpoints for managing users within a school")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Creates a new user within the authenticated administrator's school.
     *
     * @param authentication current authentication context
     * @param request user creation request payload
     * @return created user response
     */
    @Operation(
            summary = "Create user",
            description = "Creates a new user within the authenticated administrator's school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid user creation request", content = @Content),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "User is not allowed to create users", content = @Content),
            @ApiResponse(responseCode = "409", description = "User already exists", content = @Content)
    })
    @RequireTeacher
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            Authentication authentication,
            @Valid @RequestBody CreateUserRequest request
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);

        User createdUser = userService.createUser(
                actingUser.getSchool(),
                request.firstName(),
                request.lastName(),
                request.username(),
                request.password(),
                request.role()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toUserResponse(createdUser));
    }

    /**
     * Returns the authenticated user's own account data.
     *
     * @param authentication current authentication context
     * @return current user response
     */
    @Operation(
            summary = "Get my user profile",
            description = "Returns the authenticated user's own account data."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Current user returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyUser(
            Authentication authentication
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);
        return ResponseEntity.ok(toUserResponse(actingUser));
    }

    /**
     * Returns all users in the authenticated admin or manager's school.
     *
     * @param authentication current authentication context
     * @return school-scoped user responses
     */
    @Operation(
            summary = "List users",
            description = "Returns all users in the authenticated admin or manager's school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "User is not allowed to list users", content = @Content)
    })
    @RequireTeacher
    @GetMapping
    public ResponseEntity<List<UserResponse>> getUsers(
            Authentication authentication
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);
        List<UserResponse> responses = userService.findUsersInSchool(
                        actingUser.getSchool(),
                        actingUser
                ).stream()
                .map(this::toUserResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    /**
     * Disables a user within the authenticated administrator's school.
     *
     * @param authentication current authentication context
     * @param username user identifier to disable
     * @return empty response after successful disablement
     */
    @Operation(
            summary = "Disable user",
            description = "Disables a user within the authenticated administrator's school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User disabled"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "User is not allowed to disable users", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Cannot disable the last active teacher", content = @Content)
    })
    @RequireTeacher
    @PatchMapping("/{username}/disable")
    public ResponseEntity<Void> disableUser(
            Authentication authentication,
            @Parameter(
                    description = "Identifier of the user to disable",
                    required = true,
                    schema = @Schema(format = "string")
            )
            @PathVariable String username
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);
        userService.disableUser(actingUser.getSchool(), username, actingUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Enables a user within the authenticated administrator's school.
     *
     * @param authentication current authentication context
     * @param username user identifier to enable
     * @return empty response after successful enablement
     */
    @Operation(
            summary = "Enable user",
            description = "Enables a user within the authenticated administrator's school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User enabled"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "User is not allowed to enable users", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    })
    @RequireTeacher
    @PatchMapping("/{username}/enable")
    public ResponseEntity<Void> enableUser(
            Authentication authentication,
            @Parameter(
                    description = "Identifier of the user to enable",
                    required = true,
                    schema = @Schema(format = "string")
            )
            @PathVariable String username
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);
        userService.enableUser(actingUser.getSchool(), username, actingUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Updates a user's profile information within the authenticated administrator's school.
     * Only provided fields will be updated; null fields are ignored.
     *
     * @param authentication current authentication context
     * @param username user identifier to update
     * @param request profile update request payload with optional fields
     * @return empty response after successful update
     */
    @Operation(
            summary = "Update user profile",
            description = "Updates a user's profile information within the authenticated administrator's school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Invalid user update request", content = @Content),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "User is not allowed to update users", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content),
            @ApiResponse(
                    responseCode = "409",
                    description = "Email already exists in school or the change would remove the last active teacher",
                    content = @Content
            )
    })
    @RequireTeacher
    @PatchMapping("/{username}")
    public ResponseEntity<Void> updateUser(
            Authentication authentication,
            @Parameter(
                    description = "Identifier of the user to update",
                    required = true,
                    schema = @Schema(format = "string")
            )
            @PathVariable String username,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);
        userService.updateUser(
                actingUser.getSchool(),
                username,
                request,
                actingUser
        );
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a user permanently from the authenticated administrator's school.
     *
     * @param authentication current authentication context
     * @param username user identifier to delete
     * @return empty response after successful deletion
     */
    @Operation(
            summary = "Delete user",
            description = "Permanently deletes a user from the authenticated administrator's school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "User is not allowed to delete users", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Cannot delete the last active teacher", content = @Content)
    })
    @RequireTeacher
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteUser(
            Authentication authentication,
            @Parameter(
                    description = "Identifier of the user to delete",
                    required = true,
                    schema = @Schema(format = "string")
            )
            @PathVariable String username
    ) {
        User actingUser = authenticatedUserResolver.resolve(authentication);
        userService.deleteUser(actingUser.getSchool(), username, actingUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Maps a user entity to an API response.
     *
     * @param user user entity to map
     * @return mapped user response
     */
    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.isActive(),
                user.getSchool().getSchoolId(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
