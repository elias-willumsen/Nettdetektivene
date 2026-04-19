package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.notebook;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook.NotebookService;

/**
 * Controller for teacher notebook endpoints.
 * 
 * Current support:
 * - teachers can read a student's private notes
 * Current limitation:
 * - full correction/censorship is not yet supported by the database schema
 */
@RestController
@RequestMapping("/api/teacher/notebook")
public class TeacherNotebookController {

    private final NotebookService notebookService;

    public TeacherNotebookController(NotebookService notebookService) {
        this.notebookService = notebookService;
    }

    /**
     * Returns all private notes for one student, for teacher view.
     * 
     * @param studentId the id of the student/user
     * @return a list of the student's private notes
     */
    @GetMapping("/{studentId}/private-notes")
    public List<PrivateNoteResponse> getStudentPrivateNotes(@PathVariable Integer studentId) {
        return notebookService.getPrivateNotesForTeacher(studentId);
    }
   

}
