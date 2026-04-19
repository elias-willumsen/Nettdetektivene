package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

/**
 * Response for a student's private note.
 */
public record PrivateNoteResponse(
    Integer id,
    Integer userId,
    Integer stopId,
    String title,
    String content
) {

}
