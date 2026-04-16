package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload representing authentication credentials submitted during login.
 *
 * @param organizationName organization name used to locate the tenant
 * @param email user login identifier within the organization
 * @param password raw password submitted by the client
 */
@Schema(description = "Request payload containing organization-specific user login credentials.")
public record LoginRequest(
        @Schema(description = "Organization name used to locate the tenant.", example = "Acme Restaurant")
        @NotBlank
        @Size(max = 100)
        String organizationName,

        @Schema(description = "Email address of the user logging in.", example = "manager@acme.no")
        @NotBlank
        @Size(max = 254)
        @Email
        String email,

        @Schema(description = "Raw password submitted by the client.", example = "Sup3rSecret!")
        @NotBlank
        @Size(min = 8, max = 255)
        String password
) {
}
