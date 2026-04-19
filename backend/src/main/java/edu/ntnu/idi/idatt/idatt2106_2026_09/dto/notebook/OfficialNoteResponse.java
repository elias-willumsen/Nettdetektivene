package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

/**
 * Response DTO for official notes that a student has unlocked.
 */
public record OfficialNoteResponse(
    Integer id,
    Integer levelId,
    Integer stopId,
    String stopTitle,
    String title,
    String content
) {

}
