package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

/**
 * Request for creating or updating a student's private note.
 * 
 * Note:
 * Database requires title NOT NULL, 
 * so title should be present, or backend must provide a default value.
 */
public record UpdatePrivateNoteRequest(
    String title,
    String content
) {

}
