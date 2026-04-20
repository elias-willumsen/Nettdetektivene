package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response playload representing official notes that a student has unlocked.
 * 
 * @param id the unique id of the official note
 * @param levelId the id of the level connected to a note
 * @param stopId the id of the stop connected to a note
 * @param stopTitle the title of the stop
 * @param title the title of the official note
 * @param content the content of the official note
 */
@Schema(description = "Response playload representing official notes.")
public record OfficialNoteResponse(

    @Schema(description = "Unique id of the private note", example = "1")
    Integer id,

    @Schema(description = "Id of the level connected to a stop", example = "3")
    Integer levelId,

    @Schema(description = "Id of the stop connected to the official note", example = "1")
    Integer stopId,

    @Schema(description = "Title of the stop connected to the note", example = "Nyhetskvartalet")
    String stopTitle,

    @Schema(description = "Title of the official note", example = "Clickbait")
    String title,

    @Schema(description = "Content of the official note", example = "Sjekk overskrifter nøye")
    String content
) {

}
