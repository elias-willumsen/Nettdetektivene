package edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NotebookService}.
 * Verifies authorisation rules, notes constraints,
 * completion permissions, and repository-driven state changes.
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
     * Ensures that official notes for pupils are mapped and return when unlocked.
     */
    @Test
    void getUnlockedOfficialNotesForStudent_shouldReturnMappedOfficialNotes() {
        User user = new User();
        user.setUsername("feidafe");

        TaskProgress task = new TaskProgress();
        ReflectionTestUtils.setField(task, "id", UUID.randomUUID());

        StopPointProgress stop = new StopPointProgress();
        ReflectionTestUtils.setField(stop, "id", UUID.randomUUID());
        stop.setName("Nyhetskvartalet");

        task.setStopPointProgress(stop);

        OfficialNote note = new OfficialNote();
        note.setTaskProgress(task);
        note.setTitle("Clickbait");
        note.setContent("Sjekk overskrifter nøye.");

        when(taskProgressRepository.findByStopPointProgress_GameSession_UserAndCompletedTrue(user))
                .thenReturn(List.of(task));

        when(officialNoteRepository.findByTaskProgresses(List.of(task)))
                .thenReturn(List.of(note));

        List<OfficialNoteResponse> result =
                notebookService.getUnlockedOfficialNotesForStudent(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Nyhetskvartalet", result.getFirst().stopTitle());
        assertEquals("Clickbait", result.getFirst().title());
    }

    /**
     * Ensures that getting private notes for pupil are fetched and returned
     */
    @Test
    void getPrivateNotesForStudent_shouldReturnMappedPrivateNotes() {
        User user = user("feidafe");
        StopPointProgress stopPoint = stopPointProgress();

        PrivateNote note = new PrivateNote();
        note.setUser(user);
        note.setStopPointProgress(stopPoint);
        note.setTitle("Mine tanker");
        note.setContent("Jeg lærte mye.");

        when(privateNoteRepository.findByUserOrderByStopPointProgressAsc(user)).thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStudent(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(user.getUsername(), result.getFirst().username());
        assertEquals(stopPoint.getId(), result.getFirst().stopPointProgressId());
        assertEquals("Mine tanker", result.getFirst().title());
        assertEquals("Jeg lærte mye.", result.getFirst().content());
    }

    /**
     * Ensures that private notes are returned when fetched if existing.
     */
    @Test
    void getPrivateNoteForStop_shouldReturnExistingNoteIfFound() {
        User user = user("feidafe");
        StopPointProgress stopPoint = stopPointProgress();

        PrivateNote note = new PrivateNote();
        note.setUser(user);
        note.setStopPointProgress(stopPoint);
        note.setTitle("Refleksjon");
        note.setContent("Jeg lærte å sjekke kilder.");

        when(privateNoteRepository.findAllByUserAndStopPointProgress(user, stopPoint))
                .thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStop(user, stopPoint);

        assertNotNull(result);
        assertEquals(user.getUsername(), result.getFirst().username());
        assertEquals(stopPoint.getId(), result.getFirst().stopPointProgressId());
        assertEquals("Refleksjon", result.getFirst().title());
        assertEquals("Jeg lærte å sjekke kilder.", result.getFirst().content());
    }

    /**
     * Ensures that fetching private notes are returned empty if not found
     */
    @Test
    void getPrivateNoteForStop_shouldReturnEmptyDefaultNoteIfNotFound() {
        User user = user("feidafe");
        StopPointProgress stopPoint = stopPointProgress();

        when(privateNoteRepository.findAllByUserAndStopPointProgress(user, stopPoint))
        .thenReturn(List.of());

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStop(user, stopPoint);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * Ensures that creating or updating a note should create a new instance if not found
     */
    @Test
    void saveOrUpdatePrivateNote_shouldCreateNewNoteIfNotFound() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest("Mine tanker", "Ny tekst");
        User user = user("feidafe");
        StopPointProgress stopPoint = stopPointProgress();

        when(privateNoteRepository.findByUserAndStopPointProgress(user, stopPoint))
        .thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUser(user);
        savedNote.setStopPointProgress(stopPoint);
        savedNote.setTitle("Mine tanker");
        savedNote.setContent("Ny tekst");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote(user, stopPoint, request);

        assertNotNull(result);
        assertEquals(user.getUsername(), result.username());
        assertEquals(stopPoint.getId(), result.stopPointProgressId());
        assertEquals("Mine tanker", result.title());
        assertEquals("Ny tekst", result.content());
    }

    /**
     * Ensures that saving or updating an instance of private note with blank title should set default title
     */
    @Test
    void saveOrUpdatePrivateNote_shouldUseDefaultTitleWhenTitleIsBlank() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(" ", "Innhold");
        User user = user("feidafe");
        StopPointProgress stopPoint = stopPointProgress();
        when(privateNoteRepository.findByUserAndStopPointProgress(user, stopPoint)).thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUser(user);
        savedNote.setStopPointProgress(stopPoint);
        savedNote.setTitle("Refleksjon");
        savedNote.setContent("Innhold");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote(user, stopPoint, request);

        assertEquals("Refleksjon", result.title());
        assertEquals("Innhold", result.content());
    }

    /**
     * Ensures that authorised teachers could fetch pupil's private notes
     */
    @Test
    void getPrivateNotesForTeacher_shouldReturnStudentNotes_whenTeacherAuthorized() {
        User teacher = user("teacher1");
        teacher.setRole(SystemRole.TEACHER);

        User student = user("student1");

        School school = new School();
        ReflectionTestUtils.setField(school, "schoolId", UUID.randomUUID());

        teacher.setSchool(school);
        student.setSchool(school);

        StopPointProgress stopPoint = stopPointProgress();

        PrivateNote note = new PrivateNote();
        note.setUser(student);
        note.setStopPointProgress(stopPoint);
        note.setTitle("Note");
        note.setContent("Content");

        when(privateNoteRepository.findByUserOrderByStopPointProgressAsc(student))
                .thenReturn(List.of(note));

        List<PrivateNoteResponse> result =
                notebookService.getPrivateNotesForTeacher(teacher, student);

        assertEquals(1, result.size());
        assertEquals("student1", result.getFirst().username());

        verify(authorizationService).ensureTeacher(teacher, school);
    }

    /**
     * Ensures that unauthorised teachers could not fetch pupil's private notes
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
                .when(authorizationService)
                .ensureTeacher(teacher, school);

        assertThrows(
                AccessDeniedException.class,
                () -> notebookService.getPrivateNotesForTeacher(teacher, student)
        );

        verify(authorizationService).ensureTeacher(teacher, school);
    }

    /**
     * Ensures that content is trimmed when saving or updating a note
     */
    @Test
    void saveOrUpdatePrivateNote_shouldTrimContent() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest("Tittel", "   tekst med mellomrom   ");
        User user = user("feidafe");
        StopPointProgress stopPoint = stopPointProgress();
        when(privateNoteRepository.findByUserAndStopPointProgress(user, stopPoint))
        .thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUser(user);
        savedNote.setStopPointProgress(stopPoint);
        savedNote.setTitle("Tittel");
        savedNote.setContent("tekst med mellomrom");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote(user, stopPoint, request);

        assertEquals("tekst med mellomrom", result.content());
    }

    /**
     * Helper method to create a user fixture.
     * @param username the username of the user
     * @return the user fixture
     */
    private User user(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }

    /**
     * Helper method to create a stop point progress fixture.
     * @return the stop point progress fixture
     */
    private StopPointProgress stopPointProgress() {
        StopPointProgress stopPoint = new StopPointProgress();
        ReflectionTestUtils.setField(stopPoint, "id", UUID.randomUUID());
        return stopPoint;
    }
}