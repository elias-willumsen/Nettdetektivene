package edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook;

import java.util.List;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.TaskProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.OfficialNoteRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.PrivateNoteRepository;

/**
 * Service for notebook logic.
 * This service handles:
 * - reading unlocked official notes for a student
 * - reading private notes for a student
 * - reading one private note for a stop
 * - creating or updatin a student's private note
 * - giving teachers read access to student private notes
 * 
 * Limitation:
 * The current database schema supports teacher read access, 
 * but not full correction/censorship with persistence.
 */
@Service
@RequiredArgsConstructor
public class NotebookService {
    
    private final OfficialNoteRepository officialNoteRepository;
    private final PrivateNoteRepository privateNoteRepository;
    private final AuthorizationService authorizationService;
    private final TaskProgressRepository taskProgressRepository;

    /**
     * Returns all unlocked official notes for one student.
     * These are the premade notes the student has unlocked through the game.
     * 
     * @param user the student user
     * @return a list of official notes unlocked by the student
     */
    public List<OfficialNoteResponse> getUnlockedOfficialNotesForStudent(User user) {

        List<TaskProgress> unlockedTasks = taskProgressRepository.findByStopPointProgress_GameSession_UserAndCompletedTrue(user);

        return officialNoteRepository.findByTaskProgresses(unlockedTasks)
                .stream()
                .map(this::mapOfficialNoteToResponse)
                .toList();
    }
    
    /**
     * Returns all private notes for one student.
     * These are the student's own notes/reflections.
     * 
     * @param user the student user
     * @return a list of private notes belonging to the student
     */
    public List<PrivateNoteResponse> getPrivateNotesForStudent(User user) {
        return privateNoteRepository.findByUserOrderByTaskProgressAsc(user).stream()
        .map(this::mapPrivateNoteToResponse).toList();
    }

    /**
     * Returns one private note for one student and one stop.
     * If no note exists yet, an empty note structure is returned.
     * 
     * @param user the student user
     * @param taskProgress the id of the stop
     * @return the existing private note, or an empty default note structure
     */
    public PrivateNoteResponse getPrivateNoteForStop(User user, TaskProgress taskProgress) {
        validateUser(user);
        validateTaskProgress(taskProgress);

        return privateNoteRepository.findByUserAndTaskProgress(user, taskProgress)
                .map(this::mapPrivateNoteToResponse)
                .orElse(new PrivateNoteResponse(
                        null,
                        user.getUsername(),
                        taskProgress.getId(),
                        "Refleksjon",
                        ""
                ));
    }

    /**
     * Creates or updates a student's private note for one stop.
     * 
     * Database note:
     * title is NOT NULL in private_notes, so it has to provide a safe default title if needed.
     * 
     * @param user the student user
     * @param taskProgress the id of the stop
     * @param request request body containing title and content
     * @return the saved private note as a response DTO
     */
    public PrivateNoteResponse saveOrUpdatePrivateNote(
            User user,
            TaskProgress taskProgress,
            UpdatePrivateNoteRequest request
    ) {
        validateUser(user);
        validateTaskProgress(taskProgress);
        validateRequest(request);

        PrivateNote note = privateNoteRepository.findByUserAndTaskProgress(user, taskProgress)
                .orElseGet(() -> {
                    PrivateNote newNote = new PrivateNote();
                    newNote.setUser(user);
                    newNote.setTaskProgress(taskProgress);
                    return newNote;
                });

        note.setTitle(resolveTitle(request.title()));
        note.setContent(request.content() == null ? null : request.content().trim());

        return mapPrivateNoteToResponse(privateNoteRepository.save(note));
    }

    /**
     * Returns private notes for teacher view.
     * 
     * @param teacher the teacher user
     * @param student the student user
     * @return the student's private notes 
     */
    public List<PrivateNoteResponse> getPrivateNotesForTeacher(User teacher, User student) {
        validateUser(teacher);
        validateUser(student);

        authorizationService.ensureTeacher(teacher, student.getSchool());
        return getPrivateNotesForStudent(student);
    }

    /**
     * Maps a PrivateNote entity to a PrivateNoteResponse DTO.
     * 
     * @param note the PrivateNote entity from database
     * @return the mapped response DTO
     */
    private PrivateNoteResponse mapPrivateNoteToResponse(PrivateNote note) {
        return new PrivateNoteResponse(
            note.getId(),
            note.getUser().getUsername(),
            note.getTaskProgress().getId(),
            note.getTitle(),
            note.getContent()
        );
    }

    /**
     * Ensures that title is never null or blank, since title is required in the database.
     * 
     * @param title the title received from frontend
     * @return the original title if valid, otherwise a safe default
     */
    private String resolveTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Refleksjon";
        }
        return title.trim();
    }

    private OfficialNoteResponse mapOfficialNoteToResponse(OfficialNote note) {
        return new OfficialNoteResponse(
                note.getId(),
                note.getTaskProgress().getId(),
                note.getTaskProgress().getStopPointProgress().getId(),
                note.getTaskProgress().getStopPointProgress().getName(),
                note.getTitle(),
                note.getContent()
        );
    }

    private void validateUser(User user) {
        if (user == null || user.getUsername() == null) {
            throw new IllegalArgumentException("user must not be null");
        }
    }

    private void validateTaskProgress(TaskProgress taskProgress) {
        if (taskProgress == null || taskProgress.getId() == null) {
            throw new IllegalArgumentException("taskProgress must not be null");
        }
    }

    private void validateRequest(UpdatePrivateNoteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request must not be null");
        }
    }

    private void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username must not be blank");
        }
    }

}
