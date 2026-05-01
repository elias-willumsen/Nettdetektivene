package edu.ntnu.idi.idatt.idatt2106_2026_09.dto.notebook;

import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.TaskProgress;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response for a student's private note.
 */
@Schema(description = "Response payload returned after successfully created a private note for users.")
public record PrivateNoteResponse(
        @Schema(description = "Identifier of the note.", example = "13131313131313")
        UUID id,

        @Schema(description = "The player identifier.", example = "feidafe")
        String username,

        @Schema(description = "Identifier of the stopping point.", example = "2")
        UUID stopPointProgressId,

        @Schema(description = "Title of the stopping point.", example = "Postkontor")
        String stopTitle,

        @Schema(description = "Title of the note.", example = "Nyhetskvartal steg 2")
        String title,

        @Schema(description = "Content of the note.", example = "Husk å sjekke nyhetskilden.")
        String content
) {

}
