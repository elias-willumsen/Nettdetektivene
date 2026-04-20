package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response playload representing a student's private note.
 * 
 * @param id the unique id of the private note
 * @param userId the id of the student/user
 * @param stopId the id of the stop connected to a note
 * @param title the title of the private note
 * @param content the content of the private note
 */
@Schema(description = "Response playload representing a student's private note.")
public record PrivateNoteResponse(

    @Schema(description = "Unique id of the private note", example = "1")
    Integer id,

    @Schema(description = "Id of the student/user who owns the note", example = "1")
    Integer userId,

    @Schema(description = "Id of the stop connected to a note", example = "1")
    Integer stopId,

    @Schema(description = "The title of the private note", example = "Mine tanker")
    String title,

    @Schema(description = "Content of the private note", example = "Jeg lærte å være mer kritisk til kilder.")
    String content
) {

}
