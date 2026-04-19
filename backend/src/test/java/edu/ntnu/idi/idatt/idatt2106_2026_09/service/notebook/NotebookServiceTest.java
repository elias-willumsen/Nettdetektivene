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

    @Test
    void getUnlockedOfficialNotesForStudent_shouldReturnMappedOfficialNotes() {
        OfficialNoteProjection projection = mock(OfficialNoteProjection.class);

        when(projection.getId()).thenReturn(1);
        when(projection.getLevelId()).thenReturn(3);
        when(projection.getStopId()).thenReturn(1);
        when(projection.getStopTitle()).thenReturn("Nyhetskvartalet");
        when(projection.getTitle()).thenReturn("Clickbait");
        when(projection.getContent()).thenReturn("Sjekk overskrifter nøye.");

        when(officialNoteRepository.findUnlockedOfficialNotesByUserId(1)).thenReturn(List.of(projection));

        List<OfficialNoteResponse> result = notebookService.getUnlockedOfficialNotesForStudent(1);     

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Nyhetskvartalet", result.get(0).stopTitle());
        assertEquals("Clickbait", result.get(0).title());
    }

    @Test
    void getPrivateNotesForStudent_shouldReturnMappedPrivateNotes() {
        PrivateNote note = new PrivateNote();
        note.setUserId(1);
        note.setStopId(1);
        note.setTitle("Mine tanker");
        note.setContent("Jeg lærte mye.");

        when(privateNoteRepository.findByUserIdOrderByStopIdAsc(1)).thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForStudent(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).userId());
        assertEquals(1, result.get(0).stopId());
        assertEquals("Mine tanker", result.get(0).title());
    }

    @Test
    void getPrivateNoteForStop_shouldReturnExistingNoteIfFound() {
        PrivateNote note = new PrivateNote();
        note.setUserId(1);
        note.setStopId(1);
        note.setTitle("Refleksjon");
        note.setContent("Jeg lærer å sjekke kilder.");

        when(privateNoteRepository.findByUserIdAndStopId(1,1)).thenReturn(Optional.of(note));

        PrivateNoteResponse result = notebookService.getPrivateNoteForStop(1, 1);

        assertNotNull(result);
        assertEquals(1, result.userId());
        assertEquals(1, result.stopId());
        assertEquals("Refleksjon", result.title());
    }

    @Test
    void getPrivateNoteForStop_shouldReturnEmptyDefaultNoteIfNotFound() {
        when(privateNoteRepository.findByUserIdAndStopId(1, 1)).thenReturn(Optional.empty());

        PrivateNoteResponse result = notebookService.getPrivateNoteForStop(1, 1);

        assertNotNull(result);
        assertNull(result.id());
        assertEquals(1, result.userId());
        assertEquals(1, result.stopId());
        assertEquals("Refleksjon", result.title());
        assertEquals("", result.content());
    }

    @Test
    void saveOrUpdatePrivateNote_shouldCreateNewNoteIfNotFound() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest("Mine tanker", "Ny tekst");

        when(privateNoteRepository.findByUserIdAndStopId(1, 1)).thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUserId(1);
        savedNote.setStopId(1);
        savedNote.setTitle("Mine tanker");
        savedNote.setContent("Ny tekst");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote(1, 1, request);

        assertNotNull(result);
        assertEquals(1, result.userId());
        assertEquals(1, result.stopId());
        assertEquals("Mine tanker", result.title());
        assertEquals("Ny tekst", result.content());
    }

    @Test
    void saveOrUpdatePrivateNote_shouldUseDefaultTitleWhenTitleIsBlank() {
        UpdatePrivateNoteRequest request = new UpdatePrivateNoteRequest(" ", "Innhold");

        when(privateNoteRepository.findByUserIdAndStopId(1, 1)).thenReturn(Optional.empty());

        PrivateNote savedNote = new PrivateNote();
        savedNote.setUserId(1);
        savedNote.setStopId(1);
        savedNote.setTitle("Refleksjon");
        savedNote.setContent("Innhold");

        when(privateNoteRepository.save(any(PrivateNote.class))).thenReturn(savedNote);

        PrivateNoteResponse result = notebookService.saveOrUpdatePrivateNote(1, 1, request);

        assertEquals("Refleksjon", result.title());
    }

    @Test
    void getPrivateNotesForTeacher_shouldReturnStudentPrivateNotes() {
        PrivateNote note = new PrivateNote();
        note.setUserId(1);
        note.setStopId(1);
        note.setTitle("Lærer kan lese");
        note.setContent("Dette er en note.");

        when(privateNoteRepository.findByUserIdOrderByStopIdAsc(1)).thenReturn(List.of(note));

        List<PrivateNoteResponse> result = notebookService.getPrivateNotesForTeacher(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Lærer kan lese", result.get(0).title());
    }
}