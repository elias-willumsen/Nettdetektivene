package edu.ntnu.idi.idatt.idatt2106_2026_09.service.notebook;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.OfficialNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.PrivateNoteResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook.UpdatePrivateNoteRequest;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.notebook.PrivateNote;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.notebook.OfficialNoteProjection;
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
@Transactional
public class NotebookService {
    
    private final OfficialNoteRepository officialNoteRepository;
    private final PrivateNoteRepository privateNoteRepository;

    public NotebookService(
        OfficialNoteRepository officialNoteRepository,
        PrivateNoteRepository privateNoteRepository
    ) {
        this.officialNoteRepository = officialNoteRepository;
        this.privateNoteRepository = privateNoteRepository;
    }

    /**
     * Returns all unlocked official notes for one student.
     * These are the premade notes the student has unlocked through the game.
     * 
     * @param studentId the id of the student/user
     * @return a list of official notes unlocked by the student
     */
    public List<OfficialNoteResponse> getUnlockedOfficialNotesForStudent(Integer studentId) {
        List<OfficialNoteProjection> rows = officialNoteRepository.findUnlockedOfficialNotesByUserId(studentId);
        return rows.stream().map(row -> new OfficialNoteResponse(
            row.getId(),
            row.getLevelId(),
            row.getStopId(),
            row.getStopTitle(),
            row.getTitle(),
            row.getContent()
        ))
        .toList();
    }
    
    /**
     * Returns all private notes for one student.
     * These are the student's own notes/reflections.
     * 
     * @param studentId the id of the student/user
     * @return a list of private notes belonging to the student
     */
    public List<PrivateNoteResponse> getPrivateNotesForStudent(Integer studentId) {
        return privateNoteRepository.findByUserIdOrderByStopIdAsc(studentId).stream()
        .map(this::mapPrivateNoteToResponse).toList();
    }

    /**
     * Returns one private note for one student and one stop.
     * If no note exists yet, an empty note structure is returned.
     * 
     * @param studentId the id of the student/user
     * @param stopId the id of the stop
     * @return the existing private note, or an empty default note structure
     */
    public PrivateNoteResponse getPrivateNoteForStop(Integer studentId, Integer stopId) {
        return privateNoteRepository.findByUserIdAndStopId(studentId, stopId)
        .map(this::mapPrivateNoteToResponse).orElse(new PrivateNoteResponse(
            null, 
            studentId, 
            stopId, 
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
     * @param studentId the id of the student/user
     * @param stopId the id of the stop
     * @param requset request body containing title and content
     * @return the saved private note as a response DTO
     */
    public PrivateNoteResponse saveOrUpdatePrivateNote(
        Integer studentId,
        Integer stopId,
        UpdatePrivateNoteRequest requset
    ) {
        PrivateNote note = privateNoteRepository.findByUserIdAndStopId(studentId, stopId).orElseGet(() -> {
            PrivateNote newNote = new PrivateNote();
            newNote.setUserId(studentId);
            newNote.setStopId(stopId);
            return newNote;
        });

        note.setTitle(resolveTitle(requset.title()));
        note.setContent(requset.content());

        PrivateNote saved = privateNoteRepository.save(note);
        return mapPrivateNoteToResponse(saved);
    }

    /**
     * Returns private notes for teacher view.
     * 
     * @param studentId the id of the student/user
     * @return
     */
    public List<PrivateNoteResponse> getPrivateNotesForTeacher(Integer studentId) {
        return getPrivateNotesForStudent(studentId);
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
            note.getUserId(),
            note.getStopId(),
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
        return title;
    }

}
