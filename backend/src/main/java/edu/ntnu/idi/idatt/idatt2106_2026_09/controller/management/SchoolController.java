package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.management;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.CreateSchoolRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.management.SchoolResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.management.SchoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing school bootstrap operations.
 */
@Tag(name = "School Management", description = "Endpoints for school bootstrap and lookup")
@RestController
@RequestMapping("/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Creates a new school and provisions the initial teacher account.
     *
     * @param request school bootstrap request payload
     * @return created school response
     */
    @Operation(
            summary = "Create school",
            description = "Creates a new school and provisions the initial teacher account."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "School created"),
            @ApiResponse(responseCode = "400", description = "Invalid school request payload", content = @Content),
            @ApiResponse(responseCode = "409", description = "School or teacher already exists", content = @Content)
    })
    @PostMapping
    public ResponseEntity<SchoolResponse> createSchool(
            @Valid @RequestBody CreateSchoolRequest request
    ) {
        SchoolResponse response = schoolService.createSchool(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Returns the school belonging to the currently authenticated user.
     *
     * @param authentication current authenticated principal
     * @return school's response for the authenticated user's school
     */
    @Operation(
            summary = "Get my school",
            description = "Returns the school belonging to the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "School returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<SchoolResponse> getMySchool(
            Authentication authentication
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        UUID schoolId = user.getSchool().getSchoolId();
        SchoolResponse response = schoolService.getSchoolById(schoolId);
        return ResponseEntity.ok(response);
    }
}
