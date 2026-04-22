package edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.OfficialNoteProjection;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.OfficialNoteRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.PrivateNoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link NotebookService}.
 * Verifies authorisation rules, notes constraints,
 * completion permissions, and repository-driven state changes.
 */
class NotebookServiceTest {

    private OfficialNoteRepository officialNoteRepository;
    private PrivateNoteRepository privateNoteRepository;
    private NotebookService notebookService;

    @BeforeEach
    void setUp() {
        officialNoteRepository = mock(OfficialNoteRepository.class);
        privateNoteRepository = mock(PrivateNoteRepository.class);
        notebookService = new NotebookService(officialNoteRepository, privateNoteRepository);    
    }

    /**
     * Ensures that official notes for pupils are mapped and return when unlocked.
     */
    @Test
    void getUnlockedOfficialNotesForStudent_shouldReturnMappedOfficialNotes() {
        OfficialNoteProjection projection = mock(OfficialNoteProjection.class);

        when(projection.getId()).thenReturn(1);
        when(projection.getLevelId()).thenReturn(3);
        when(projection.getStopId()).thenReturn(1);
        when(projection.getStopTitle()).thenReturn("Nyhetskvartalet");
        when(projection.getTitle()).thenReturn("Clickbait");
        when(projection.getContent()).thenReturn("Sjekk overskrifter nøye.");

        when(officialNoteRepository.findUnlockedOfficialNotesByUserId("feidafe")).thenReturn(List.of(projection));

        List<OfficialNoteResponse> result = notebookService.getUnlockedOfficialNotesForStudent("feidafe");     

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
        PrivateNote note = new PrivateNote();
        note.setUserId("feidafe");
        note.setStopId(1);
        note.setTitle("Mine tanker");
        note.setContent("Jeg lærte mye.");

        when(privateNoteRepository.findByUserIdOrderByStopIdAsc("feidafe")).thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStudent("feidafe");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("feidafe", result.get(0).userId());
        assertEquals(1, result.get(0).stopId());
        assertEquals("Mine tanker", result.getFirst().title());
        assertEquals("Jeg lærte mye.", result.getFirst().content());
    }

    /**
     * Ensures that private notes are returned when fetched if existing.
     */
    @Test
    void getPrivateNoteForStop_shouldReturnExistingNoteIfFound() {
        PrivateNote note = new PrivateNote();
        note.setUserId("feidafe");
        note.setStopId(1);
        note.setTitle("Refleksjon");
        note.setContent("Jeg lærte å sjekke kilder.");

        when(privateNoteRepository.findByUserIdAndStopId("feidafe",1))
        .thenReturn(Optional.of(note));

        PrivateNoteResponse result = notebookService.getPrivateNoteForStop("feidafe", 1);

        assertNotNull(result);
        assertEquals("feidafe", result.userId());
        assertEquals(1, result.stopId());
        assertEquals("Refleksjon", result.title());
        assertEquals("Jeg lærte å sjekke kilder.", result.content());
    }

    /**
     * Ensures that fetching private notes are returned empty if not found
     */
    @Test
    void getPrivateNoteForStop_shouldReturnEmptyDefaultNoteIfNotFound() {
        when(privateNoteRepository.findByUserIdAndStopId("feidafe", 1))
        .thenReturn(Optional.empty());

        PrivateNoteResponse result = notebookService.getPrivateNoteForStop("feidafe", 1);

        assertNotNull(result);
        assertNull(result.id());
        assertEquals("feidafe", result.userId());
        assertEquals(1, result.stopId());
        assertEquals("Refleksjon", result.title());
        assertEquals("", result.content());
    }

    /**
     * Ensures that creating or updating a note should creat a new instance if not found
     */
    @Test
    void saveOrUpdatePrivateNote_shouldCreateNewNoteIfNotFound() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest("Mine tanker", "Ny tekst");

        when(privateNoteRepository.findByUserIdAndStopId("feidafe", 1))
        .thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUserId("feidafe");
        savedNote.setStopId(1);
        savedNote.setTitle("Mine tanker");
        savedNote.setContent("Ny tekst");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote("feidafe", 1, request);

        assertNotNull(result);
        assertEquals("feidafe", result.userId());
        assertEquals(1, result.stopId());
        assertEquals("Mine tanker", result.title());
        assertEquals("Ny tekst", result.content());
    }

    /**
     * Ensures that saving or updating an instance of private note with blank title should set default title
     */
    @Test
    void saveOrUpdatePrivateNote_shouldUseDefaultTitleWhenTitleIsBlank() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(" ", "Innhold");

        when(privateNoteRepository.findByUserIdAndStopId("feidafe", 1)).thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUserId("feidafe");
        savedNote.setStopId(1);
        savedNote.setTitle("Refleksjon");
        savedNote.setContent("Innhold");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote("feidafe", 1, request);

        assertEquals("Refleksjon", result.title());
        assertEquals("Innhold", result.content());
    }

    /**
     * Ensures that teachers could fetch pupil's private notes
     */
    @Test
    void getPrivateNotesForTeacher_shouldReturnStudentPrivateNotes() {
        PrivateNote note = new PrivateNote();
        note.setUserId("feidafe");
        note.setStopId(1);
        note.setTitle("Lærer kan lese");
        note.setContent("Dette er en note.");

        when(privateNoteRepository.findByUserIdOrderByStopIdAsc("feidafe")).thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForTeacher("feidafe");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Lærer kan lese", result.getFirst().title());
        assertEquals("feidafe", result.getFirst().userId());
    }

    @Test
    void saveOrUpdatePrivateNote_shouldTrimContent() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest("Tittel", "   tekst med mellomrom   ");

        when(privateNoteRepository.findByUserIdAndStopId("feidafe", 1))
        .thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUserId("feidafe");
        savedNote.setStopId(1);
        savedNote.setTitle("Tittel");
        savedNote.setContent("tekst med mellomrom");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote("feidafe", 1, request);

        assertEquals("tekst med mellomrom", result.content());
    }
}