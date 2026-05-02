package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * Request for creating or updating a student's private note.
 * Note:
 * Database requires title NOT NULL, backend provides a default value.
 */
@Schema(description = "Request payload for updating a private notebook page.")
public record UpdatePrivateNoteRequest(
        @Schema(description = "Title of the note.", example = "Nyhetskvartal steg 1")
        @Size(max = 50)
        String title,

        @Schema(description = "Content of the note.", example = "Sjekk om fakta er gyldig.")
        @Size(max = 5000)
        String content
) {

}
