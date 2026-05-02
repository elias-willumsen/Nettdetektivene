package edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook;

import java.util.List;
import java.util.UUID;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.TaskProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.StopResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.OfficialNoteRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.PrivateNoteRepository;

/**
 * Business logic for the pupil notebook feature.
 *
 * <p>Handles retrieval of unlocked official notes (hints earned by completing game tasks),
 * and full CRUD for a pupil's personal private notes. Access is gated on
 * {@link edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress#isUnlocked()};
 * pupils may only read or write notes for stops they have unlocked.</p>
 *
 * <p>All methods run within a transaction so that lazy-loaded associations on
 * {@link edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress} and
 * {@link edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote} remain
 * accessible throughout the call.</p>
 */
@Service
@Transactional
@RequiredArgsConstructor
public class NotebookService {

    private final OfficialNoteRepository officialNoteRepository;
    private final PrivateNoteRepository privateNoteRepository;
    private final AuthorizationService authorizationService;
    private final TaskProgressRepository taskProgressRepository;
    private final StopPointProgressRepository stopPointProgressRepository;

    /**
     * Returns all stops the student has unlocked, ordered by sequence number.
     *
     * @param user the authenticated pupil
     * @return stops available for notebook interaction
     */
    public List<StopResponse> getUnlockedStopsForStudent(User user) {
        return stopPointProgressRepository
                .findByGameSession_UserAndUnlockedTrueOrderBySequenceNumberAsc(user)
                .stream()
                .map(s -> new StopResponse(s.getId(), s.getName()))
                .toList();
    }

    /**
     * Returns all official notes unlocked by the student through completed game tasks.
     *
     * @param user the authenticated pupil
     * @return official notes for every completed task, mapped to response DTOs
     */
    public List<OfficialNoteResponse> getUnlockedOfficialNotesForStudent(User user) {
        List<TaskProgress> completedTasks =
                taskProgressRepository.findByStopPointProgress_GameSession_UserAndCompletedTrue(user);

        return officialNoteRepository.findByTaskProgresses(completedTasks)
                .stream()
                .map(this::mapOfficialNoteToResponse)
                .toList();
    }

    /**
     * Returns all private notes written by the student, ordered by stop.
     *
     * @param user the authenticated pupil
     * @return all private notes for the student
     */
    public List<PrivateNoteResponse> getPrivateNotesForStudent(User user) {
        return privateNoteRepository.findByUserOrderByStopPointProgressAsc(user).stream()
                .map(this::mapPrivateNoteToResponse).toList();
    }

    /**
     * Returns all private notes the student has written for a specific stop.
     *
     * @param user               the authenticated pupil
     * @param stopPointProgressId the ID of the stop point progress record
     * @return private notes for the stop, or an empty list if none exist
     * @throws org.springframework.web.server.ResponseStatusException 404 if the stop is not found,
     *         403 if the stop is locked or belongs to another user
     */
    public List<PrivateNoteResponse> getPrivateNotesForStop(User user, UUID stopPointProgressId) {
        validateUser(user);
        StopPointProgress stop = resolveStop(stopPointProgressId);
        validateStopAccess(user, stop);

        return privateNoteRepository
                .findAllByUserAndStopPointProgress(user, stop)
                .stream()
                .map(this::mapPrivateNoteToResponse)
                .toList();
    }

    /**
     * Creates a new private note for the student at the given stop.
     *
     * <p>If the request title is blank or null the note is titled "Refleksjon".</p>
     *
     * @param user               the authenticated pupil
     * @param stopPointProgressId the ID of the stop point progress record
     * @param request            title and content for the new note
     * @return the created note as a response DTO
     * @throws org.springframework.web.server.ResponseStatusException 404 if the stop is not found,
     *         403 if the stop is locked or belongs to another user
     */
    public PrivateNoteResponse createPrivateNote(
            User user,
            UUID stopPointProgressId,
            UpdatePrivateNoteRequest request
    ) {
        validateUser(user);
        StopPointProgress stop = resolveStop(stopPointProgressId);
        validateStopAccess(user, stop);

        PrivateNote note = new PrivateNote();
        note.setUser(user);
        note.setStopPointProgress(stop);
        note.setTitle(resolveTitle(request.title()));
        note.setContent(request.content() == null ? null : request.content().trim());

        return mapPrivateNoteToResponse(privateNoteRepository.save(note));
    }

    /**
     * Updates the title and content of an existing private note owned by the student.
     *
     * @param user    the authenticated pupil
     * @param noteId  the ID of the note to update
     * @param request new title and content values
     * @return the updated note as a response DTO
     * @throws org.springframework.web.server.ResponseStatusException 404 if the note is not found
     *         or does not belong to the user
     */
    public PrivateNoteResponse updatePrivateNote(
            User user,
            UUID noteId,
            UpdatePrivateNoteRequest request
    ) {
        validateUser(user);

        PrivateNote note = privateNoteRepository.findByIdAndUser(noteId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Private note not found"));

        note.setTitle(resolveTitle(request.title()));
        note.setContent(request.content() == null ? null : request.content().trim());

        return mapPrivateNoteToResponse(privateNoteRepository.save(note));
    }

    /**
     * Deletes a private note owned by the student.
     *
     * @param user   the authenticated pupil
     * @param noteId the ID of the note to delete
     * @throws org.springframework.web.server.ResponseStatusException 404 if the note is not found
     *         or does not belong to the user
     */
    public void deletePrivateNote(User user, UUID noteId) {
        validateUser(user);

        PrivateNote note = privateNoteRepository.findByIdAndUser(noteId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Private note not found"));

        privateNoteRepository.delete(note);
    }

    /**
     * Returns all private notes written by a student, for display in the teacher dashboard.
     *
     * @param teacher the authenticated teacher
     * @param student the student whose notes to retrieve
     * @return all private notes for the student
     * @throws org.springframework.security.access.AccessDeniedException if the teacher does not
     *         belong to the same school as the student
     */
    public List<PrivateNoteResponse> getPrivateNotesForTeacher(User teacher, User student) {
        validateUser(teacher);
        validateUser(student);

        authorizationService.ensureTeacher(teacher, student.getSchool());
        return getPrivateNotesForStudent(student);
    }

    /**
     * Loads a stop point progress by ID with its game session eagerly fetched.
     *
     * @param stopPointProgressId the stop ID
     * @return the matching stop
     * @throws org.springframework.web.server.ResponseStatusException 404 if not found
     */
    private StopPointProgress resolveStop(UUID stopPointProgressId) {
        return stopPointProgressRepository.findByIdWithGameSession(stopPointProgressId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Stop point progress not found"));
    }

    /**
     * Asserts that the user owns the stop and that it is unlocked.
     *
     * @param user the authenticated pupil
     * @param stop the stop to validate access for
     * @throws org.springframework.web.server.ResponseStatusException 403 if the stop belongs to
     *         another user or is not yet unlocked
     */
    private void validateStopAccess(User user, StopPointProgress stop) {
        if (!stop.getGameSession().getUser().getUsername().equals(user.getUsername())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Stop does not belong to user");
        }
        if (!stop.isUnlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Stop is not unlocked");
        }
    }

    /**
     * Maps a {@link PrivateNote} entity to its response DTO.
     *
     * @param note the entity to map
     * @return the corresponding response DTO
     */
    private PrivateNoteResponse mapPrivateNoteToResponse(PrivateNote note) {
        return new PrivateNoteResponse(
                note.getId(),
                note.getUser().getUsername(),
                note.getStopPointProgress().getId(),
                note.getStopPointProgress().getName(),
                note.getTitle(),
                note.getContent()
        );
    }

    /**
     * Maps an {@link OfficialNote} entity to its response DTO.
     *
     * @param note the entity to map
     * @return the corresponding response DTO
     */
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

    /**
     * Returns the trimmed title, or "Refleksjon" if the title is blank or null.
     *
     * @param title the raw title from the request
     * @return a non-blank title string
     */
    private String resolveTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Refleksjon";
        }
        return title.trim();
    }

    /**
     * Asserts that the user object is non-null and has a username.
     *
     * @param user the user to validate
     * @throws IllegalArgumentException if the user is null or has no username
     */
    private void validateUser(User user) {
        if (user == null || user.getUsername() == null) {
            throw new IllegalArgumentException("user must not be null");
        }
    }
}
