package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.avatar;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.AvatarResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.EquipAvatarObjectRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.avatar.UpdateAvatarRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.avatar.AvatarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authenticated endpoints for reading and editing the current user's avatar.
 */
@Tag(name = "Avatar", description = "Endpoints for the authenticated user's avatar")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/avatars")
@RequiredArgsConstructor
public class AvatarController {

    private final AvatarService avatarService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Returns the authenticated user's avatar object state.
     * @param authentication current authentication
     * @return avatar object state
     */
    @Operation(
            summary = "Get my avatar",
            description = "Returns the authenticated user's avatar object state."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avatar returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<AvatarResponse> getMyAvatar(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return ResponseEntity.ok(avatarService.getMyAvatar(user));
    }

    /**
     * Saves the authenticated user's gender, colors and equipped object.
     * @param authentication current authentication
     * @param request update request
     * @return updated avatar object
     */
    @Operation(
            summary = "Save my avatar",
            description = "Saves the authenticated user's gender, colors and equipped object."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avatar updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Object is not unlocked", content = @Content),
            @ApiResponse(responseCode = "404", description = "Object not found", content = @Content)
    })
    @PutMapping("/me")
    public ResponseEntity<AvatarResponse> updateMyAvatar(
            Authentication authentication,
            @RequestBody UpdateAvatarRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        return ResponseEntity.ok(avatarService.updateMyAvatar(user, request));
    }

    /**
     * Equips one unlocked object item for the authenticated user's avatar.
     * @param authentication current authentication
     * @param request request body
     * @return updated avatar object
     */
    @Operation(
            summary = "Equip avatar object",
            description = "Equips one unlocked object item for the authenticated user's avatar."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avatar updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
            @ApiResponse(responseCode = "403", description = "Object is not unlocked", content = @Content),
            @ApiResponse(responseCode = "404", description = "Object not found", content = @Content)
    })
    @PutMapping("/me/object")
    public ResponseEntity<AvatarResponse> equipObject(
            Authentication authentication,
            @RequestBody EquipAvatarObjectRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        return ResponseEntity.ok(avatarService.equipObject(user, request));
    }

    /**
     * Removes the currently equipped object item from the authenticated user's avatar.
     * @param authentication current authentication
     * @return updated avatar object
     */
    @Operation(
            summary = "Unequip avatar object",
            description = "Removes the currently equipped object item from the authenticated user's avatar."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avatar updated"),
            @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    @DeleteMapping("/me/object")
    public ResponseEntity<AvatarResponse> unequipObject(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return ResponseEntity.ok(avatarService.unequipObject(user));
    }
}