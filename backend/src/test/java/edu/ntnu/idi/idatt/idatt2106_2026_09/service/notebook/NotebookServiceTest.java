package edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.GameSession;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.StopPointProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.School;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.OfficialNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.TaskProgressRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.OfficialNoteRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.PrivateNoteRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NotebookService}.
 */
class NotebookServiceTest {

    private OfficialNoteRepository officialNoteRepository;
    private PrivateNoteRepository privateNoteRepository;
    private NotebookService notebookService;
    private AuthorizationService authorizationService;
    private StopPointProgressRepository stopPointProgressRepository;
    private TaskProgressRepository taskProgressRepository;

    @BeforeEach
    void setUp() {
        officialNoteRepository = mock(OfficialNoteRepository.class);
        privateNoteRepository = mock(PrivateNoteRepository.class);
        authorizationService = mock(AuthorizationService.class);
        taskProgressRepository = mock(TaskProgressRepository.class);
        stopPointProgressRepository = mock(StopPointProgressRepository.class);

        notebookService = new NotebookService(
                officialNoteRepository,
                privateNoteRepository,
                authorizationService,
                taskProgressRepository,
                stopPointProgressRepository
        );
    }

    /**
     * Ensures official notes for completed tasks are mapped and returned correctly.
     */
    @Test
    void getUnlockedOfficialNotesForStudent_shouldReturnMappedOfficialNotes() {
        User user = user("feidafe");

        TaskProgress task = new TaskProgress();
        ReflectionTestUtils.setField(task, "id", UUID.randomUUID());

        StopPointProgress stop = unlockedStop(user);
        task.setStopPointProgress(stop);

        OfficialNote note = new OfficialNote();
        note.setTaskProgress(task);
        note.setTitle("Clickbait");
        note.setContent("Sjekk overskrifter nøye.");

        when(taskProgressRepository.findByStopPointProgress_GameSession_UserAndCompletedTrue(user))
                .thenReturn(List.of(task));
        when(officialNoteRepository.findByTaskProgresses(List.of(task)))
                .thenReturn(List.of(note));

        List<OfficialNoteResponse> result = notebookService.getUnlockedOfficialNotesForStudent(user);

        assertEquals(1, result.size());
        assertEquals("Nyhetskvartalet", result.getFirst().stopTitle());
        assertEquals("Clickbait", result.getFirst().title());
    }

    /**
     * Ensures all private notes for a student are returned and mapped correctly.
     */
    @Test
    void getPrivateNotesForStudent_shouldReturnMappedPrivateNotes() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);
        PrivateNote note = privateNote(user, stop, "Mine tanker", "Jeg lærte mye.");

        when(privateNoteRepository.findByUserOrderByStopPointProgressAsc(user)).thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStudent(user);

        assertEquals(1, result.size());
        assertEquals(user.getUsername(), result.getFirst().username());
        assertEquals("Mine tanker", result.getFirst().title());
        assertEquals("Jeg lærte mye.", result.getFirst().content());
    }

    /**
     * Ensures existing private notes for an unlocked stop are returned.
     */
    @Test
    void getPrivateNoteForStop_shouldReturnExistingNotes() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);
        PrivateNote note = privateNote(user, stop, "Refleksjon", "Jeg lærte å sjekke kilder.");

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));
        when(privateNoteRepository.findAllByUserAndStopPointProgress(user, stop))
                .thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStop(user, stop.getId());

        assertEquals(1, result.size());
        assertEquals("Refleksjon", result.getFirst().title());
    }

    /**
     * Ensures an empty list is returned when no private notes exist for the stop.
     */
    @Test
    void getPrivateNoteForStop_shouldReturnEmptyIfNoneExist() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));
        when(privateNoteRepository.findAllByUserAndStopPointProgress(user, stop))
                .thenReturn(List.of());

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStop(user, stop.getId());

        assertTrue(result.isEmpty());
    }

    /**
     * Ensures a 403 is thrown when the requested stop is not yet unlocked.
     */
    @Test
    void getPrivateNoteForStop_shouldThrow_whenStopIsLocked() {
        User user = user("feidafe");
        StopPointProgress stop = lockedStop(user);

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));

        assertThrows(ResponseStatusException.class,
                () -> notebookService.getPrivateNotesForStop(user, stop.getId()));
    }

    /**
     * Ensures a new private note is persisted and the response is returned correctly.
     */
    @Test
    void createPrivateNote_shouldCreateAndReturnNote() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(null, "Nytt innhold");

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));
        PrivateNote saved = privateNote(user, stop, "Refleksjon", "Nytt innhold");
        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(saved);

        PrivateNoteResponse result = notebookService.createPrivateNote(user, stop.getId(), request);

        assertEquals("Refleksjon", result.title());
        assertEquals("Nytt innhold", result.content());
        verify(privateNoteRepository).save(any(PrivateNote.class));
    }

    /**
     * Ensures a 403 is thrown when attempting to create a note at a locked stop.
     */
    @Test
    void createPrivateNote_shouldThrow_whenStopIsLocked() {
        User user = user("feidafe");
        StopPointProgress stop = lockedStop(user);

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));

        assertThrows(ResponseStatusException.class,
                () -> notebookService.createPrivateNote(user, stop.getId(),
                        new UpdatePrivateNoteRequest(null, "Innhold")));
    }

    /**
     * Ensures a 403 is thrown when the stop belongs to a different user.
     */
    @Test
    void createPrivateNote_shouldThrow_whenStopBelongsToOtherUser() {
        User user = user("feidafe");
        User other = user("otherUser");
        StopPointProgress stop = unlockedStop(other);

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));

        assertThrows(ResponseStatusException.class,
                () -> notebookService.createPrivateNote(user, stop.getId(),
                        new UpdatePrivateNoteRequest(null, "Innhold")));
    }

    /**
     * Ensures a blank request title is replaced with the default title "Refleksjon".
     */
    @Test
    void createPrivateNote_shouldUseDefaultTitle_whenTitleIsBlank() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest("  ", "Innhold");

        when(stopPointProgressRepository.findByIdWithGameSession(stop.getId())).thenReturn(Optional.of(stop));
        PrivateNote saved = privateNote(user, stop, "Refleksjon", "Innhold");
        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(saved);

        PrivateNoteResponse result = notebookService.createPrivateNote(user, stop.getId(), request);

        assertEquals("Refleksjon", result.title());
    }

    /**
     * Ensures an existing private note is updated and the response reflects the new values.
     */
    @Test
    void updatePrivateNote_shouldUpdateAndReturnNote() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);
        UUID noteId = UUID.randomUUID();
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(null, "Oppdatert innhold");

        PrivateNote existing = privateNote(user, stop, "Refleksjon", "Gammelt innhold");
        ReflectionTestUtils.setField(existing, "id", noteId);
        when(privateNoteRepository.findByIdAndUser(noteId, user)).thenReturn(Optional.of(existing));

        PrivateNote saved = privateNote(user, stop, "Refleksjon", "Oppdatert innhold");
        when(privateNoteRepository.save(existing)).thenReturn(saved);

        PrivateNoteResponse result = notebookService.updatePrivateNote(user, noteId, request);

        assertEquals("Oppdatert innhold", result.content());
        verify(privateNoteRepository).save(existing);
    }

    /**
     * Ensures a 404 is thrown when no note with the given ID belongs to the user.
     */
    @Test
    void updatePrivateNote_shouldThrow_whenNoteNotFound() {
        User user = user("feidafe");
        UUID noteId = UUID.randomUUID();
        when(privateNoteRepository.findByIdAndUser(noteId, user)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> notebookService.updatePrivateNote(user, noteId,
                        new UpdatePrivateNoteRequest(null, "Innhold")));
    }

    /**
     * Ensures the repository delete is called when the note exists and belongs to the user.
     */
    @Test
    void deletePrivateNote_shouldDelete_whenNoteExists() {
        User user = user("feidafe");
        StopPointProgress stop = unlockedStop(user);
        UUID noteId = UUID.randomUUID();

        PrivateNote note = privateNote(user, stop, "Refleksjon", "Innhold");
        when(privateNoteRepository.findByIdAndUser(noteId, user)).thenReturn(Optional.of(note));

        notebookService.deletePrivateNote(user, noteId);

        verify(privateNoteRepository).delete(note);
    }

    /**
     * Ensures a 404 is thrown when no note with the given ID belongs to the user.
     */
    @Test
    void deletePrivateNote_shouldThrow_whenNoteNotFound() {
        User user = user("feidafe");
        UUID noteId = UUID.randomUUID();
        when(privateNoteRepository.findByIdAndUser(noteId, user)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> notebookService.deletePrivateNote(user, noteId));
    }

    /**
     * Ensures a teacher can retrieve a student's private notes when they share the same school.
     */
    @Test
    void getPrivateNotesForTeacher_shouldReturnStudentNotes_whenAuthorized() {
        User teacher = user("teacher1");
        teacher.setRole(SystemRole.TEACHER);
        User student = user("student1");

        School school = new School();
        ReflectionTestUtils.setField(school, "schoolId", UUID.randomUUID());
        teacher.setSchool(school);
        student.setSchool(school);

        StopPointProgress stop = unlockedStop(student);
        PrivateNote note = privateNote(student, stop, "Note", "Content");

        when(privateNoteRepository.findByUserOrderByStopPointProgressAsc(student))
                .thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForTeacher(teacher, student);

        assertEquals(1, result.size());
        assertEquals("student1", result.getFirst().username());
        verify(authorizationService).ensureTeacher(teacher, school);
    }

    /**
     * Ensures an {@link org.springframework.security.access.AccessDeniedException} is thrown
     * when the requesting user does not have the teacher role.
     */
    @Test
    void getPrivateNotesForTeacher_shouldThrow_whenNotTeacher() {
        User teacher = user("notTeacher");
        teacher.setRole(SystemRole.PUPIL);
        User student = user("student1");

        School school = new School();
        ReflectionTestUtils.setField(school, "schoolId", UUID.randomUUID());
        teacher.setSchool(school);
        student.setSchool(school);

        doThrow(new AccessDeniedException("Only teacher"))
                .when(authorizationService).ensureTeacher(teacher, school);

        assertThrows(AccessDeniedException.class,
                () -> notebookService.getPrivateNotesForTeacher(teacher, student));
    }

    // --- Fixtures ---

    private User user(String username) {
        User u = new User();
        u.setUsername(username);
        return u;
    }

    private StopPointProgress unlockedStop(User owner) {
        GameSession session = new GameSession();
        ReflectionTestUtils.setField(session, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(session, "user", owner);

        StopPointProgress stop = new StopPointProgress();
        ReflectionTestUtils.setField(stop, "id", UUID.randomUUID());
        stop.setName("Nyhetskvartalet");
        stop.setUnlocked(true);
        ReflectionTestUtils.setField(stop, "gameSession", session);
        return stop;
    }

    private StopPointProgress lockedStop(User owner) {
        GameSession session = new GameSession();
        ReflectionTestUtils.setField(session, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(session, "user", owner);

        StopPointProgress stop = new StopPointProgress();
        ReflectionTestUtils.setField(stop, "id", UUID.randomUUID());
        stop.setName("Nyhetskvartalet");
        stop.setUnlocked(false);
        ReflectionTestUtils.setField(stop, "gameSession", session);
        return stop;
    }

    private PrivateNote privateNote(User user, StopPointProgress stop, String title, String content) {
        PrivateNote note = new PrivateNote();
        ReflectionTestUtils.setField(note, "id", UUID.randomUUID());
        note.setUser(user);
        note.setStopPointProgress(stop);
        note.setTitle(title);
        note.setContent(content);
        return note;
    }
}
