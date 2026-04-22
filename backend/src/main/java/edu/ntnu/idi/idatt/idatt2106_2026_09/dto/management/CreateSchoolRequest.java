package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.PasswordPolicy;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Represents the request payload used to create a new school
 * and bootstrap its initial teacher account.
 *
 * @param schoolName school name to create
 * @param teacherFirstName first name of the initial teacher
 * @param teacherLastName last name of the initial teacher
 * @param teacherUsername username of the initial teacher
 * @param teacherPassword raw password for the initial teacher
 */
@Schema(description = "Request payload for creating a new school and its initial teachers.")
public record CreateSchoolRequest(
        @Schema(description = "Name of the school to create.", example = "Oslo Handelsgymnassium")
        @NotBlank
        @Size(max = 100)
        String schoolName,

        @Schema(description = "First name of the initial teacher.", example = "Anna")
        @NotBlank
        @Size(max = 100)
        String teacherFirstName,

        @Schema(description = "Last name of the initial teacher.", example = "Hansen")
        @NotBlank
        @Size(max = 100)
        String teacherLastName,

        @Schema(description = "Username of the initial teacher.", example = "annahsn")
        @NotBlank
        @Email
        @Size(max = 254)
        String teacherUsername,

        @Schema(description = "Raw password for the initial teacher.", example = "Sup3rSecret!")
        @NotBlank
        @Size(min = 8, max = 255)
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        String teacherPassword
) {
}
