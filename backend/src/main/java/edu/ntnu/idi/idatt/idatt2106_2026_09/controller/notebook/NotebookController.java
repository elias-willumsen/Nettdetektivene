package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;

import java.util.List;
import java.util.UUID;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointProgressRepository;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook.NotebookService;

import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller for notebook endpoints.
 *
 * Current support:
 * - students can read official notes and add private notes
 * - teachers can read a student's private notes
 * Current limitation:
 * - full correction/censorship is not yet supported by the database schema
 */
@Tag(name = "Notebook", description = "Endpoints for official and private notebook notes")
@RestController
@RequestMapping("/notebook")
@RequiredArgsConstructor
public class NotebookController {

    private final NotebookService notebookService;
    private final AuthenticatedUserResolver authenticatedUserResolver;
    private final StopPointProgressRepository stopPointProgressRepository;
    private final UserRepository userRepository;

    /**
     * Returns all unlocked official notes for one student.
     * 
     * @return a list of unlocked official notes
     */
    @Operation(
            summary = "Get my unlocked official notes",
            description = "Returns all official notes unlocked by the authenticated student."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Official notes returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping("/me/official-notes")
    public List<OfficialNoteResponse> getOfficialNotes(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.getUnlockedOfficialNotesForStudent(user);
    }

    /**
     * Returns all private notes for one student.
     * 
     * @return a list of the student's private notes
     */
    @Operation(
            summary = "Get my private notes",
            description = "Returns all private notes belonging to the authenticated student."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Private notes returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/me/private-notes")
    public List<PrivateNoteResponse> getPrivateNotes(Authentication authentication) {
        User user = authenticatedUserResolver.resolve(authentication);
        return notebookService.getPrivateNotesForStudent(user);
    }

    /**
     * Returns one private note for a specific stop.
     * 
     * @param stopPointProgressId the id of the stop
     * @return the private note for the given stop, or an empty default note
     */
    @Operation(
            summary = "Get my private note for a stop",
            description = "Returns the authenticated student's private note for a specific stop progress."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Private note returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Stop progress not found", content = @Content)
    })
    @GetMapping("/me/private-notes/{stopPointProgressId}")
    public List<PrivateNoteResponse> getPrivateNotesForStop(
            Authentication authentication,
            @PathVariable UUID stopPointProgressId
    ) {
        StopPointProgress stopPointProgress = stopPointProgressRepository.findById(stopPointProgressId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stop point progress not found"
                ));

        User user = authenticatedUserResolver.resolve(authentication);

        return notebookService.getPrivateNotesForStop(user, stopPointProgress);
    }

    /**
     * Creates or updates a private note for a specific stop.
     * 
     * @param stopPointProgressId the id of the stop
     * @param request request body containing title and content
     * @return the saved or updated private note
     */
    @Operation(
            summary = "Create or update my private note",
            description = "Creates or updates the authenticated student's private note for a specific task progress."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Private note saved"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "404", description = "Stop point progress not found", content = @Content)
    })
    @PutMapping("/me/private-notes/{stopPointProgressId}")
    public PrivateNoteResponse saveOrUpdatePrivateNote(
            Authentication authentication,
        @PathVariable UUID stopPointProgressId,
        @Valid @RequestBody UpdatePrivateNoteRequest request
    ) {
        User user = authenticatedUserResolver.resolve(authentication);
        StopPointProgress stopPointProgress = stopPointProgressRepository.findById(stopPointProgressId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stop point progress not found"));
        return notebookService.saveOrUpdatePrivateNote(user, stopPointProgress, request);
    }

    /**
     * Returns all private notes for one student, for teacher view.
     *
     * @param username the student username
     * @return a list of the student's private notes
     */
    @Operation(
            summary = "Get student private notes",
            description = "Allows a teacher to view private notes for a student in their school."
    )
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
