package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response for a student's private note.
 */
@Schema(description = "Response payload returned after successfully created a private note for users.")
public record PrivateNoteResponse(
        @Schema(description = "Identifier of the note.", example = "13")
        Integer id,

        @Schema(description = "Identifier of the player.", example = "051213")
        Integer userId,

        @Schema(description = "Identifier of the stopping point.", example = "NYKV02")
        Integer stopId,

        @Schema(description = "Title of the note.", example = "Nyhetskvartal steg 2")
        String title,

        @Schema(description = "Content of the note.", example = "Husk å sjekke nyhetskilden.")
        String content
) {

}
