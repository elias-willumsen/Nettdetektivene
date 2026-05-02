package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;

import java.util.List;
import java.util.UUID;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.RequireTeacher;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.StopResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook.NotebookService;

import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST controller for the pupil notebook feature.
 *
 * <p>Exposes endpoints for pupils to browse their unlocked stops, read official
 * (hint) notes earned through gameplay, and manage personal private notes per stop.
 * A separate read-only endpoint is available for teachers to inspect a student's notes.</p>
 */
@Tag(name = "Notebook", description = "Endpoints for official and private notebook notes")
@RestController
@RequestMapping("/notebook")
@RequiredArgsConstructor
public class NotebookController {

    private final NotebookService notebookService;
    private final AuthenticatedUserResolver authenticatedUserResolver;
    private final UserRepository userRepository;

    @Operation(summary = "Get my unlocked stops")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stops returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/me/stops")
    public List<StopResponse> getStops(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.getUnlockedStopsForStudent(user);
    }

    @Operation(summary = "Get my unlocked official notes")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Official notes returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/me/official-notes")
    public List<OfficialNoteResponse> getOfficialNotes(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.getUnlockedOfficialNotesForStudent(user);
    }

    @Operation(summary = "Get all my private notes")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Private notes returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/me/private-notes")
    public List<PrivateNoteResponse> getPrivateNotes(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.getPrivateNotesForStudent(user);
    }

    @Operation(summary = "Get my private notes for a stop")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Private notes returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Stop is locked or not owned by user", content = @Content),
            @ApiResponse(responseCode = "404", description = "Stop not found", content = @Content)
    })
    @GetMapping("/me/private-notes/{stopPointProgressId}")
    public List<PrivateNoteResponse> getPrivateNotesForStop(
            Authentication authentication,
            @PathVariable UUID stopPointProgressId
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.getPrivateNotesForStop(user, stopPointProgressId);
    }

    @Operation(summary = "Create a new private note for a stop")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Private note created"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Stop is locked or not owned by user", content = @Content),
            @ApiResponse(responseCode = "404", description = "Stop not found", content = @Content)
    })
    @PostMapping("/me/private-notes/{stopPointProgressId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PrivateNoteResponse createPrivateNote(
            Authentication authentication,
            @PathVariable UUID stopPointProgressId,
            @Valid @RequestBody UpdatePrivateNoteRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.createPrivateNote(user, stopPointProgressId, request);
    }

    @Operation(summary = "Update an existing private note")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Private note updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Note not found or not owned by user", content = @Content)
    })
    @PutMapping("/me/private-notes/{noteId}")
    public PrivateNoteResponse updatePrivateNote(
            Authentication authentication,
            @PathVariable UUID noteId,
            @Valid @RequestBody UpdatePrivateNoteRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.updatePrivateNote(user, noteId, request);
    }

    @Operation(summary = "Delete a private note")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Private note deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Note not found or not owned by user", content = @Content)
    })
    @DeleteMapping("/me/private-notes/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePrivateNote(
            Authentication authentication,
            @PathVariable UUID noteId
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        notebookService.deletePrivateNote(user, noteId);
    }

    @Operation(summary = "Get student private notes (teacher view)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student private notes returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Teacher access required", content = @Content),
            @ApiResponse(responseCode = "404", description = "Student not found", content = @Content)
    })
    @RequireTeacher
    @GetMapping("/students/{username}/private-notes")
    public List<PrivateNoteResponse> getStudentPrivateNotes(
            Authentication authentication,
            @PathVariable String username) {

        User teacher = authenticatedUserResolver.resolve(authentication);
        User student = userRepository.findById(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return notebookService.getPrivateNotesForTeacher(teacher, student);
    }

}
