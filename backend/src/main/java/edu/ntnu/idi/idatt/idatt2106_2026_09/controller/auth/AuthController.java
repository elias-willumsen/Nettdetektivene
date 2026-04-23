package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.auth;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.LoginResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RegisterResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.auth.RefreshTokenRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.AuthService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.NoSuchAlgorithmException;

/**
 * REST controller exposing authentication endpoints for login, register
 * token refresh, and logout operations.
 */
@Tag(name = "Authentication", description = "Endpoints for login, token refresh, and logout")
@RestController
@RequestMapping({"/auth", "/api/auth"})
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegistrationService registrationService;

    @Operation(
            summary = "Register user",
            description = "Registers a new user and connects the user to a school."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registration successful"),
            @ApiResponse(responseCode = "400", description = "Invalid registration request payload", content = @Content),
            @ApiResponse(responseCode = "409", description = "Username already exists", content = @Content)
    })
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response = registrationService.register(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Authenticates a user and returns access and refresh tokens.
     *
     * @param request login request payload
     * @return authentication response with issued tokens
     * @throws NoSuchAlgorithmException if algorithm fails
     */
    @Operation(
            summary = "Authenticate user",
            description = "Authenticates a user and returns access and refresh tokens."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "400", description = "Invalid login request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) throws NoSuchAlgorithmException {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Rotates a refresh token and returns a new access and refresh token pair.
     *
     * @param request refresh token request payload
     * @return authentication response with rotated tokens
     */
    @Operation(
            summary = "Refresh authentication tokens",
            description = "Rotates a valid refresh token and returns a new access and refresh token pair."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tokens refreshed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid refresh token request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Refresh token is invalid or expired", content = @Content)
    })
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        LoginResponse response = authService.refresh(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Revokes a refresh token and terminates the corresponding session.
     *
     * @param request refresh token request payload
     * @return empty response after successful logout
     */
    @Operation(
            summary = "Logout session",
            description = "Revokes a refresh token and terminates the corresponding session. "
                    + "The operation is best-effort and still returns success when the token has already become invalid."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Session terminated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid refresh token request payload", content = @Content)
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
