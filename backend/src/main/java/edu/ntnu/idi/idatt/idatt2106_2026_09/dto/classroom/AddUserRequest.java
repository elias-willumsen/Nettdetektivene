package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.classroom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for adding a user (student or co-teacher) to a classroom by username.
 *
 * @param username the username of the user to add
 */
@Schema(description = "Payload for adding a user to a classroom by username.")
public record AddUserRequest(

        @NotBlank(message = "username must not be blank")
        @Size(max = 50, message = "username must not exceed 50 characters")
        @Schema(description = "Username of the user to add.", example = "detektiv.kari")
        String username
) {}
