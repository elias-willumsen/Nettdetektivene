package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;

import java.util.List;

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

/**
 * Controller for student notebook endpoints.
 */
@RestController
@RequestMapping("/api/notebook")
public class NotebookController {

    private final NotebookService notebookService;

    public NotebookController(NotebookService notebookService) {
        this.notebookService = notebookService;
    }

    /**
     * Returns all unlocked official notes for one student.
     * 
     * @param studentId the id of the student/user
     * @return a list of unlocked official notes
     */    
    @GetMapping("/{username}/official-notes")
    public List<OfficialNoteResponse> getOfficialNotes(@PathVariable String username) {
        return notebookService.getUnlockedOfficialNotesForStudent(username);
    }

    /**
     * Returns all private notes for one student.
     * 
     * @param username the student username
     * @return a list of the student's private notes
     */
    @GetMapping("/{username}/private-notes")
    public List<PrivateNoteResponse> getPrivateNotes(@PathVariable String username) {
        return notebookService.getPrivateNotesForStudent(username);
    }

    /**
     * Returns one private note for a specific stop.
     * 
     * @param username the student username
     * @param stopId the id of the stop
     * @return the private note for the given stop, or an empty default note
     */
    @GetMapping("/{username}/private-notes/{stopId}")
    public PrivateNoteResponse getPrivateNoteForStop(
        @PathVariable String username,
        @PathVariable Integer stopId
    ) {
        return notebookService.getPrivateNoteForStop(username, stopId);
    }

    /**
     * Creates or updates a private note for a specific stop.
     * 
     * @param username the student username
     * @param stop the id of the stop
     * @param request request body containing title and content
     * @return the saved or updated private note
     */
    @PutMapping("/{username}/private-notes/{stopId}")
    public PrivateNoteResponse saveOrUpdatePrivateNote(
        @PathVariable String username,
        @PathVariable Integer stopId,
        @Valid @RequestBody UpdatePrivateNoteRequest request
    ) {
        return notebookService.saveOrUpdatePrivateNote(username, stopId, request);
    }

}
