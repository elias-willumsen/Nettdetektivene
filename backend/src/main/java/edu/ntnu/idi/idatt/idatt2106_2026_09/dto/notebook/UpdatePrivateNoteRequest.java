package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * Request playload for creating or updating a student's private note.
 * 
 * @param title the title of the note
 * @param content the body of the note
 * 
 * Note:
 * Database requires title NOT NULL, backend provides a default value.
 */
@Schema(description = "Request playload for creating and updating a student's private note.")
public record UpdatePrivateNoteRequest(

    @Schema(description = "Title of the private note", example = "Mine tanker" )
    @Size(max = 50)
    String title,

    @Schema(description = "Content of the private note", example = "Jeg lærte å være mer kritisk til kilder.")
    String content
) {

}
